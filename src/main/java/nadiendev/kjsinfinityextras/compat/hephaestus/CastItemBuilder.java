package nadiendev.kjsinfinityextras.compat.hephaestus;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class CastItemBuilder extends ItemBuilder {
    private transient String langKey;
    private transient String madeFrom;
    private transient String fluid = "hephaestus:molten_copper";
    private transient int fluidAmount = 90;
    private transient int coolingTime = 60;

    public CastItemBuilder(ResourceLocation id) {
        super(id);
        texture("hephaestus:item/blank_cast");
    }

    public CastItemBuilder madeFrom(String ingredient) {
        this.madeFrom = ingredient;
        return this;
    }

    public CastItemBuilder madeWith(String fluid, int amount) {
        this.fluid = fluid;
        this.fluidAmount = Math.max(1, amount);
        return this;
    }

    public CastItemBuilder coolingTime(int ticks) {
        this.coolingTime = Math.max(1, ticks);
        return this;
    }

    public CastItemBuilder lang(String key) {
        this.langKey = key;
        translationKey(key);
        return this;
    }

    @Override
    public Item transformObject(Item obj) {
        return ScriptLang.applyKey(super.transformObject(obj), langKey);
    }

    @Override
    public void generateLang(LangKubeEvent lang) {
        if (ScriptLang.generatesBuilderLang(this, langKey)) {
            super.generateLang(lang);
        }
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        super.generateData(generator);

        if (madeFrom == null) {
            return;
        }

        try {
            JsonObject json = new JsonObject();
            json.addProperty("type", "hephaestus:casting_table");
            json.add("cast", HephaestusJson.ingredient(madeFrom));
            json.addProperty("cast_consumed", true);
            json.add("fluid", HephaestusJson.fluid(fluid, fluidAmount));
            json.addProperty("result", id.toString());
            json.addProperty("cooling_time", coolingTime);
            generator.json(ResourceLocation.fromNamespaceAndPath("kubejs", "recipe/hephaestus/cast/" + id.getNamespace() + "/" + id.getPath()), json);
        } catch (Exception ex) {
            HephaestusJson.error("Failed to generate the creation recipe of cast '" + id + "'", ex);
        }
    }
}
