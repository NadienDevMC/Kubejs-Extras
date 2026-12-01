package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class CoolantBuilder {
    public final ResourceLocation id;
    @Nullable
    NCFluidBuilder cold;
    @Nullable
    NCFluidBuilder hot;
    private String coldId;
    private String hotId;
    private int amount = 10;
    private Integer fissionHeat;
    private Integer fusionCooling;
    private Long acceleratorHeat;
    private Long acceleratorMinimumKelvin;
    private Integer heatExchanger;

    public CoolantBuilder(ResourceLocation id) {
        this.id = id;
        this.cold = new NCFluidBuilder(id);
        this.cold.temperature(20);
        ResourceLocation hotLocation = id.withPath("hot_" + id.getPath());
        this.hot = new NCFluidBuilder(hotLocation);
        this.hot.temperature(1000);
        this.coldId = id.toString();
        this.hotId = hotLocation.toString();
    }

    public CoolantBuilder coldFluid(String fluid) {
        this.cold = null;
        this.coldId = fluid;
        return this;
    }

    public CoolantBuilder hotFluid(String fluid) {
        this.hot = null;
        this.hotId = fluid;
        return this;
    }

    public CoolantBuilder cold(Consumer<NCFluidBuilder> consumer) {
        if (cold != null) {
            consumer.accept(cold);
        }
        return this;
    }

    public CoolantBuilder hot(Consumer<NCFluidBuilder> consumer) {
        if (hot != null) {
            consumer.accept(hot);
        }
        return this;
    }

    public CoolantBuilder color(int rgb) {
        if (cold != null) {
            cold.color(rgb);
        }
        return this;
    }

    public CoolantBuilder hotColor(int rgb) {
        if (hot != null) {
            hot.color(rgb);
        }
        return this;
    }

    public CoolantBuilder displayName(String name) {
        if (cold != null) {
            cold.displayName(Component.literal(name));
        }
        if (hot != null) {
            hot.displayName(Component.literal("Hot " + name));
        }
        return this;
    }

    public CoolantBuilder amount(int amount) {
        this.amount = amount;
        return this;
    }

    public CoolantBuilder fissionHeat(int heatRequired) {
        this.fissionHeat = heatRequired;
        return this;
    }

    public CoolantBuilder fusionCooling(int coolingRate) {
        this.fusionCooling = coolingRate;
        return this;
    }

    public CoolantBuilder acceleratorHeat(long heatPerMb) {
        this.acceleratorHeat = heatPerMb;
        return this;
    }

    public CoolantBuilder acceleratorHeat(long heatPerMb, long minimumKelvin) {
        this.acceleratorHeat = heatPerMb;
        this.acceleratorMinimumKelvin = minimumKelvin;
        return this;
    }

    public CoolantBuilder heatExchanger(int heat) {
        this.heatExchanger = heat;
        return this;
    }

    public CoolantBuilder radioactive(boolean radioactive) {
        if (cold != null) {
            cold.radioactive(radioactive);
        }
        if (hot != null) {
            hot.radioactive(radioactive);
        }
        return this;
    }

    public CoolantBuilder radiation(String isotope, double atoms) {
        if (cold != null) {
            cold.radiation(isotope, atoms);
        }
        if (hot != null) {
            hot.radiation(isotope, atoms);
        }
        return this;
    }

    void generateData(KubeDataGenerator generator) {
        if (!checkFluid(coldId, cold != null, "coldFluid") | !checkFluid(hotId, hot != null, "hotFluid")) {
            return;
        }

        boolean any = fissionHeat != null || fusionCooling != null || acceleratorHeat != null || heatExchanger != null;
        String base = "recipe/nuclearcraft/coolant/" + id.getNamespace() + "/" + id.getPath() + "/";

        if (fissionHeat != null || !any) {
            JsonObject json = pair("nuclearcraft:fission_boiling", coldId, hotId, amount);
            json.addProperty("heat_required", fissionHeat != null ? fissionHeat : 100);
            generator.json(KubeJSInfinityExtras.id(base + "fission_boiling"), json);
        }

        if (fusionCooling != null) {
            JsonObject json = pair("nuclearcraft:fusion_coolant", coldId, hotId, amount);
            json.addProperty("cooling_rate", fusionCooling);
            generator.json(KubeJSInfinityExtras.id(base + "fusion_coolant"), json);
        }

        if (acceleratorHeat != null) {
            JsonObject json = pair("nuclearcraft:accelerator_coolant", coldId, hotId, 1);
            json.addProperty("heat_per_mb", acceleratorHeat);
            if (acceleratorMinimumKelvin != null) {
                json.addProperty("minimum_temperature_k", acceleratorMinimumKelvin);
            }
            generator.json(KubeJSInfinityExtras.id(base + "accelerator_coolant"), json);
        }

        if (heatExchanger != null) {
            JsonObject json = pair("nuclearcraft:heat_exchanger", hotId, coldId, amount);
            json.addProperty("heat", heatExchanger);
            generator.json(KubeJSInfinityExtras.id(base + "heat_exchanger"), json);
        }
    }

    private boolean checkFluid(String fluid, boolean registeredHere, String method) {
        if (registeredHere) {
            return true;
        }

        if (fluid.startsWith("#")) {
            if (method.equals("hotFluid") || heatExchanger != null) {
                warn("." + method + "('" + fluid + "'): this fluid is a recipe output (the hot fluid, or the cold one with .heatExchanger) and can not be a tag, use a fluid id");
                return false;
            }

            return true;
        }

        ResourceLocation location = ResourceLocation.tryParse(fluid);

        if (location == null || !BuiltInRegistries.FLUID.containsKey(location)) {
            warn("." + method + "('" + fluid + "'): fluid does not exist; remove ." + method + " to register " + id.getNamespace() + ":"
                + (method.equals("hotFluid") ? "hot_" : "") + id.getPath() + " instead");
            return false;
        }

        return true;
    }

    private void warn(String message) {
        String text = "NuclearCraft coolant '" + id + "' " + message + ". Its recipes were not generated.";
        ConsoleJS.STARTUP.warn(text);
        KubeJSInfinityExtras.LOGGER.warn(text);
    }

    private static JsonObject pair(String type, String input, String output, int amount) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        json.add("input_fluid", fluid(input, amount));
        json.add("output_fluid", fluid(output, amount));
        return json;
    }

    private static JsonObject fluid(String fluid, int amount) {
        JsonObject json = new JsonObject();
        json.addProperty("amount", amount);

        if (fluid.startsWith("#")) {
            json.addProperty("tag", fluid.substring(1));
        } else {
            json.addProperty("fluid", fluid);
        }

        return json;
    }
}
