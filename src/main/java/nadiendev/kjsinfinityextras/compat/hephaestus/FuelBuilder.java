package nadiendev.kjsinfinityextras.compat.hephaestus;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.LinkedHashMap;
import java.util.Map;

public class FuelBuilder {
    static final Map<ResourceLocation, FuelBuilder> ALL = new LinkedHashMap<>();

    public final ResourceLocation fluid;
    private int temperature = 1000;
    private String ingredient;
    private String result;
    private int resultAmount = 1000;
    private int time = 100;

    public FuelBuilder(ResourceLocation fluid) {
        this.fluid = fluid;
    }

    public FuelBuilder temperature(int heat) {
        this.temperature = Math.max(1, heat);
        return this;
    }

    public FuelBuilder heat(int heat) {
        return temperature(heat);
    }

    public FuelBuilder melts(String ingredient) {
        this.ingredient = ingredient;
        return this;
    }

    public FuelBuilder result(String fluid, int amount) {
        this.result = fluid;
        this.resultAmount = Math.max(1, amount);
        return this;
    }

    public FuelBuilder time(int ticks) {
        this.time = Math.max(1, ticks);
        return this;
    }

    @HideFromJS
    public void generate(KubeDataGenerator generator) {
        Fluid fluidValue = BuiltInRegistries.FLUID.get(fluid);

        if (fluidValue == Fluids.EMPTY) {
            HephaestusJson.error("Hephaestus fuel '" + fluid + "': unknown fluid, skipped");
            return;
        }

        String input = ingredient;

        if (input == null) {
            Item bucket = fluidValue.getBucket();

            if (bucket == Items.AIR) {
                HephaestusJson.error("Hephaestus fuel '" + fluid + "' has no bucket: set the melted item with .melts('item'), skipped");
                return;
            }

            input = BuiltInRegistries.ITEM.getKey(bucket).toString();
        }

        JsonObject json = new JsonObject();
        json.addProperty("type", "hephaestus:melting");
        json.add("ingredient", HephaestusJson.ingredient(input));
        json.add("result", HephaestusJson.fluid(result != null ? result : fluid.toString(), resultAmount));
        json.add("fuel", HephaestusJson.fluid(fluid.toString(), 50));
        json.addProperty("temperature", temperature);
        json.addProperty("time", time);
        generator.json(ResourceLocation.fromNamespaceAndPath("kubejs", "recipe/hephaestus/fuel/" + fluid.getNamespace() + "/" + fluid.getPath()), json);
    }
}
