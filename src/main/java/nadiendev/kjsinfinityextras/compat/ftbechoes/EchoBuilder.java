package nadiendev.kjsinfinityextras.compat.ftbechoes;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class EchoBuilder {
    public final ResourceLocation id;
    private Component title;
    private final List<EchoStageBuilder> stages = new ArrayList<>();
    @Nullable
    private Component allComplete;
    @Nullable
    private JsonObject model;

    public EchoBuilder(ResourceLocation id) {
        this.id = id;
        this.title = Component.literal(id.getPath());
    }

    public EchoBuilder title(Component title) {
        this.title = title;
        return this;
    }

    public EchoBuilder stage(Consumer<EchoStageBuilder> stage) {
        EchoStageBuilder builder = new EchoStageBuilder();

        try {
            stage.accept(builder);
        } catch (Exception ex) {
            ConsoleJS.SERVER.error("FTB Echoes: stage " + (stages.size() + 1) + " of echo '" + id + "' failed: " + ex.getMessage());
            return this;
        }

        stages.add(builder);
        return this;
    }

    public EchoBuilder allComplete(Component text) {
        this.allComplete = text;
        return this;
    }

    public EchoBuilder villager(String type, String profession, int level) {
        return villager(type, profession, level, true);
    }

    public EchoBuilder villager(String type, String profession, int level, boolean showHat) {
        JsonObject data = new JsonObject();
        data.addProperty("type", type);
        data.addProperty("profession", profession);
        data.addProperty("level", Math.clamp(level, 1, 5));
        model = new JsonObject();
        model.addProperty("show", true);
        model.add("villager_data", data);
        model.addProperty("show_hat", showHat);
        return this;
    }

    public EchoBuilder noModel() {
        JsonObject data = new JsonObject();
        data.addProperty("type", "minecraft:plains");
        data.addProperty("profession", "minecraft:none");
        data.addProperty("level", 1);
        model = new JsonObject();
        model.addProperty("show", false);
        model.add("villager_data", data);
        model.addProperty("show_hat", false);
        return this;
    }

    JsonObject toJson() {
        if (stages.isEmpty()) {
            ConsoleJS.SERVER.warn("FTB Echoes: echo '" + id + "' has no stages");
        }

        boolean anyLore = stages.stream().anyMatch(EchoStageBuilder::hasLore);

        if (anyLore && !stages.stream().allMatch(EchoStageBuilder::hasLore)) {
            ConsoleJS.SERVER.error("FTB Echoes: echo '" + id + "' mixes stages with and without lore; FTB Echoes requires all or none");
        }

        JsonObject json = new JsonObject();
        json.addProperty("id", id.toString());
        json.add("title", EchoJson.component(title));
        JsonArray stageArray = new JsonArray();

        for (int i = 0; i < stages.size(); i++) {
            stageArray.add(stages.get(i).toJson(id, i));
        }

        json.add("stages", stageArray);

        if (allComplete != null) {
            json.add("all_complete", EchoJson.component(allComplete));
        }

        if (model != null) {
            json.add("model", model);
        }

        return json;
    }
}
