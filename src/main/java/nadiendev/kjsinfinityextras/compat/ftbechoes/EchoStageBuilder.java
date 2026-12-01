package nadiendev.kjsinfinityextras.compat.ftbechoes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

public class EchoStageBuilder {
    private Component title = Component.literal("");
    private boolean showTitleInLore = true;
    private final List<JsonObject> lore = new ArrayList<>();
    private Component notReady = Component.literal("");
    private Component ready = Component.literal("");
    @Nullable
    private Component completed;
    private String requiredStage = "";
    private final List<EchoShopBuilder> shop = new ArrayList<>();
    @Nullable
    private EchoRewardBuilder reward;

    public EchoStageBuilder title(Component title) {
        this.title = title;
        return this;
    }

    public EchoStageBuilder hideTitleInLore() {
        this.showTitleInLore = false;
        return this;
    }

    public EchoStageBuilder requiredStage(String stage) {
        this.requiredStage = stage;
        return this;
    }

    public EchoStageBuilder notReady(Component text) {
        this.notReady = text;
        return this;
    }

    public EchoStageBuilder ready(Component text) {
        this.ready = text;
        return this;
    }

    public EchoStageBuilder completed(Component text) {
        this.completed = text;
        return this;
    }

    public EchoStageBuilder text(Component text) {
        JsonObject json = entry("text");
        json.add("text", EchoJson.component(text));
        lore.add(json);
        return this;
    }

    public EchoStageBuilder image(ResourceLocation texture) {
        return image(texture, 32, 32, "left");
    }

    public EchoStageBuilder image(ResourceLocation texture, int width, int height) {
        return image(texture, width, height, "left");
    }

    public EchoStageBuilder image(ResourceLocation texture, int width, int height, String align) {
        String a = align.toLowerCase(Locale.ROOT);

        if (!a.equals("left") && !a.equals("center") && !a.equals("right")) {
            ConsoleJS.SERVER.warn("FTB Echoes: image align must be left, center or right (got '" + align + "'), using left");
            a = "left";
        }

        JsonObject json = entry("image");
        json.addProperty("location", texture.toString());
        json.addProperty("width", Math.max(1, width));
        json.addProperty("height", Math.max(1, height));
        json.addProperty("align", a);
        lore.add(json);
        return this;
    }

    public EchoStageBuilder audio(ResourceLocation sound) {
        JsonObject json = entry("audio");
        json.addProperty("location", sound.toString());
        lore.add(json);
        return this;
    }

    public EchoStageBuilder audio(ResourceLocation sound, Component text) {
        JsonObject json = entry("audio");
        json.addProperty("location", sound.toString());
        json.add("text", EchoJson.component(text));
        lore.add(json);
        return this;
    }

    public EchoStageBuilder shop(String name, Consumer<EchoShopBuilder> entry) {
        EchoShopBuilder builder = new EchoShopBuilder(name);

        try {
            entry.accept(builder);
            shop.add(builder);
        } catch (Exception ex) {
            ConsoleJS.SERVER.error("FTB Echoes: shop entry '" + name + "' failed: " + ex.getMessage());
        }

        return this;
    }

    public EchoStageBuilder reward(Consumer<EchoRewardBuilder> reward) {
        EchoRewardBuilder builder = new EchoRewardBuilder();

        try {
            reward.accept(builder);
            this.reward = builder;
        } catch (Exception ex) {
            ConsoleJS.SERVER.error("FTB Echoes: stage reward failed: " + ex.getMessage());
        }

        return this;
    }

    boolean hasLore() {
        return !lore.isEmpty();
    }

    JsonObject toJson(ResourceLocation echoId, int index) {
        if (requiredStage.isEmpty()) {
            ConsoleJS.SERVER.warn("FTB Echoes: stage " + (index + 1) + " of echo '" + echoId + "' has no .requiredStage(...)");
        }

        JsonObject json = new JsonObject();
        json.add("title", EchoJson.component(title));
        json.addProperty("show_title_in_lore", showTitleInLore);
        JsonArray loreArray = new JsonArray();
        lore.forEach(loreArray::add);
        json.add("lore", loreArray);
        json.add("not_ready", EchoJson.component(notReady));
        json.add("ready", EchoJson.component(ready));

        if (completed != null) {
            json.add("completed", EchoJson.component(completed));
        }

        json.addProperty("required_stage", requiredStage);

        if (!shop.isEmpty()) {
            JsonArray shopArray = new JsonArray();
            Set<String> names = new HashSet<>();

            for (EchoShopBuilder entry : shop) {
                JsonElement e = entry.toJson();

                if (e != null) {
                    if (!names.add(entry.name)) {
                        ConsoleJS.SERVER.error("FTB Echoes: duplicate shop entry name '" + entry.name + "' in echo '" + echoId + "'");
                    }

                    shopArray.add(e);
                }
            }

            json.add("shop_unlock", shopArray);
        }

        if (reward != null) {
            json.add("completion_reward", reward.toJson());
        }

        return json;
    }

    private static JsonObject entry(String type) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "ftbechoes:" + type);
        return json;
    }
}
