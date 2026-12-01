package nadiendev.kjsinfinityextras.compat.farmingforblockheads;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MarketCategoryBuilder {
    public final ResourceLocation id;
    private ItemStack icon = new ItemStack(Items.WHEAT_SEEDS);
    private String name;
    private String langKey;
    private int sortIndex = 100;

    public MarketCategoryBuilder(ResourceLocation id) {
        this.id = id;
    }

    public MarketCategoryBuilder icon(ItemStack icon) {
        this.icon = icon;
        return this;
    }

    public MarketCategoryBuilder tooltip(Component tooltip) {
        String key = ScriptLang.translationKey(tooltip);

        if (key != null) {
            this.langKey = key;
        } else {
            this.name = tooltip.getString();
        }

        return this;
    }

    public MarketCategoryBuilder name(Component name) {
        return tooltip(name);
    }

    public MarketCategoryBuilder displayName(Component name) {
        return tooltip(name);
    }

    public MarketCategoryBuilder lang(String key) {
        this.langKey = key;
        return this;
    }

    public MarketCategoryBuilder sortIndex(int sortIndex) {
        this.sortIndex = sortIndex;
        return this;
    }

    @HideFromJS
    public String translationKey() {
        return langKey != null ? langKey : "category." + id.getNamespace() + "." + id.getPath();
    }

    @HideFromJS
    public JsonObject toJson(RegistryOps<JsonElement> ops) {
        Component text = Component.translatableWithFallback(translationKey(), name != null ? name : ScriptLang.titleCase(id.getPath()));

        JsonObject json = new JsonObject();
        json.add("tooltip", ComponentSerialization.CODEC.encodeStart(ops, text).getOrThrow());
        json.add("icon", ItemStack.CODEC.encodeStart(ops, icon).getOrThrow());
        json.addProperty("sortIndex", sortIndex);
        return json;
    }

    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        ScriptLang.generate(event, id.getNamespace(), translationKey(), langKey, name, id.getPath());
    }
}
