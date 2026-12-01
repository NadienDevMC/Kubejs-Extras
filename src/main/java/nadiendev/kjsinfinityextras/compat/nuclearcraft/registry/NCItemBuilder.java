package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public class NCItemBuilder extends ItemBuilder {
    public enum Kind {
        PLATE("plate", "plates", "nuclearcraft:item/material/plate/iron"),
        ROD("rod", "rods", null),
        GEAR("gear", "gears", null),
        RADIOACTIVE("radioactive", null, null);

        public final String suffix;
        public final String tagFolder;
        public final String defaultTexture;

        Kind(String suffix, String tagFolder, String defaultTexture) {
            this.suffix = suffix;
            this.tagFolder = tagFolder;
            this.defaultTexture = defaultTexture;
        }
    }

    public final transient Kind kind;
    public final transient NCRadiation.Values radiation = new NCRadiation.Values();
    private transient String material;
    private transient String ingot;
    private transient boolean recipe = true;
    private transient int recipeTime = 200;
    private transient int recipeEnergy = 50;

    public NCItemBuilder(ResourceLocation id, Kind kind) {
        super(id);
        this.kind = kind;

        if (kind.defaultTexture != null) {
            texture(kind.defaultTexture);
        }

        if (kind == Kind.RADIOACTIVE) {
            radiation.radioactive(true);
        }

        setMaterial(defaultMaterial());
    }

    public static class Plate extends NCItemBuilder {
        public Plate(ResourceLocation id) {
            super(id, Kind.PLATE);
        }
    }

    public static class Rod extends NCItemBuilder {
        public Rod(ResourceLocation id) {
            super(id, Kind.ROD);
        }
    }

    public static class Gear extends NCItemBuilder {
        public Gear(ResourceLocation id) {
            super(id, Kind.GEAR);
        }
    }

    public static class Radioactive extends NCItemBuilder {
        public Radioactive(ResourceLocation id) {
            super(id, Kind.RADIOACTIVE);
        }
    }

    public static NCItemBuilder plate(ResourceLocation id) {
        return new Plate(id);
    }

    public static NCItemBuilder rod(ResourceLocation id) {
        return new Rod(id);
    }

    public static NCItemBuilder gear(ResourceLocation id) {
        return new Gear(id);
    }

    public static NCItemBuilder radioactiveItem(ResourceLocation id) {
        return new Radioactive(id);
    }

    private String defaultMaterial() {
        String path = id.getPath();
        String suffix = "_" + kind.suffix;

        if (path.endsWith(suffix)) {
            return path.substring(0, path.length() - suffix.length());
        }

        String prefix = kind.suffix + "_";
        return path.startsWith(prefix) ? path.substring(prefix.length()) : path;
    }

    private void setMaterial(String value) {
        if (kind.tagFolder != null && material != null) {
            defaultTags.remove(ResourceLocation.fromNamespaceAndPath("c", kind.tagFolder + "/" + material));
        }

        material = value.toLowerCase(Locale.ROOT);

        if (kind.tagFolder != null) {
            defaultTags.add(ResourceLocation.fromNamespaceAndPath("c", kind.tagFolder));
            defaultTags.add(ResourceLocation.fromNamespaceAndPath("c", kind.tagFolder + "/" + material));
        }
    }

    public NCItemBuilder material(String material) {
        setMaterial(material);
        return this;
    }

    public NCItemBuilder ingot(String ingot) {
        this.ingot = ingot.startsWith("#") ? ingot.substring(1) : ingot;
        return this;
    }

    public NCItemBuilder noRecipe() {
        this.recipe = false;
        return this;
    }

    public NCItemBuilder recipeTime(int ticks) {
        this.recipeTime = ticks;
        return this;
    }

    public NCItemBuilder recipeEnergy(int energyPerTick) {
        this.recipeEnergy = energyPerTick;
        return this;
    }

    public NCItemBuilder radioactive(boolean radioactive) {
        radiation.radioactive(radioactive);
        return this;
    }

    public NCItemBuilder radiation(String isotope, double atoms) {
        radiation.radiation(isotope, atoms);
        return this;
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        super.generateData(generator);
        NCRadiation.write(generator, "item", id.toString(), radiation.map());

        if (kind == Kind.PLATE && recipe) {
            String input = ingot != null ? ingot : "c:ingots/" + material;
            JsonObject json = new JsonObject();
            JsonArray conditions = new JsonArray();
            JsonObject not = new JsonObject();
            not.addProperty("type", "neoforge:not");
            JsonObject empty = new JsonObject();
            empty.addProperty("type", "neoforge:tag_empty");
            empty.addProperty("tag", input);
            not.add("value", empty);
            conditions.add(not);
            json.add("neoforge:conditions", conditions);
            json.addProperty("type", "nuclearcraft:pressurizer");
            json.addProperty("energy_per_tick", recipeEnergy);
            json.addProperty("process_time", recipeTime);
            JsonArray inputs = new JsonArray();
            JsonObject in = new JsonObject();
            in.addProperty("count", 1);
            in.addProperty("tag", input);
            inputs.add(in);
            json.add("item_inputs", inputs);
            JsonArray outputs = new JsonArray();
            JsonObject out = new JsonObject();
            out.addProperty("item", id.toString());
            outputs.add(out);
            json.add("item_outputs", outputs);
            generator.json(KubeJSInfinityExtras.id("recipe/nuclearcraft/pressurizer/" + id.getNamespace() + "/" + id.getPath()), json);
        }
    }
}
