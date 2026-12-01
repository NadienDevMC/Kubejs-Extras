package nadiendev.kjsinfinityextras.compat.mekmm;

import com.jerry.mekmm.api.datamaps.ChemicalReplicatorRecipe;
import com.jerry.mekmm.api.datamaps.FluidReplicatorRecipe;
import com.jerry.mekmm.api.datamaps.IMoreMachineDataMapTypes;
import com.jerry.mekmm.api.datamaps.ItemReplicatorRecipe;
import com.jerry.mekmm.api.datamaps.SolarHeatFluid;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.kubejs.script.data.VirtualDataMapFile;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

import java.util.ArrayList;
import java.util.List;

public final class MoreMachineDataMaps {
    private MoreMachineDataMaps() {
    }

    public static final EventGroup GROUP = EventGroup.of("MekmmEvents");
    public static final TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> RegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);

    public static final String REPLICATOR = "replicator";
    public static final String SOLAR_HEAT_FLUID = "solar_heat_fluid";

    private record Entry<D>(String target, D value) {
    }

    private static final List<Entry<ItemReplicatorRecipe>> ITEM_REPLICATOR = new ArrayList<>();
    private static final List<Entry<FluidReplicatorRecipe>> FLUID_REPLICATOR = new ArrayList<>();
    private static final List<Entry<ChemicalReplicatorRecipe>> CHEMICAL_REPLICATOR = new ArrayList<>();
    private static final List<Entry<SolarHeatFluid>> SOLAR_HEAT = new ArrayList<>();

    private static String checkTarget(String target) {
        String id = target.startsWith("#") ? target.substring(1) : target;
        ResourceLocation.parse(id);
        return target;
    }

    public static class RegistryKubeEvent implements KubeEvent {
        private final String target;

        public RegistryKubeEvent(String target) {
            this.target = target;
        }

        private void require(String expected, String method) {
            if (!expected.equals(target)) {
                throw new IllegalStateException(method + "() belongs to MekmmEvents.registry('" + expected + "'), not '" + target + "'");
            }
        }

        public void item(String idOrTag, long uuAmount) {
            require(REPLICATOR, "item");
            ITEM_REPLICATOR.add(new Entry<>(checkTarget(idOrTag), new ItemReplicatorRecipe(uuAmount)));
        }

        public void removeItem(String idOrTag) {
            require(REPLICATOR, "removeItem");
            ITEM_REPLICATOR.add(new Entry<>(checkTarget(idOrTag), null));
        }

        public void fluid(String idOrTag, int inputAmount, long uuAmount, int outputAmount) {
            require(REPLICATOR, "fluid");
            FLUID_REPLICATOR.add(new Entry<>(checkTarget(idOrTag), new FluidReplicatorRecipe(inputAmount, uuAmount, outputAmount)));
        }

        public void removeFluid(String idOrTag) {
            require(REPLICATOR, "removeFluid");
            FLUID_REPLICATOR.add(new Entry<>(checkTarget(idOrTag), null));
        }

        public void chemical(String idOrTag, long inputAmount, long uuAmount, long outputAmount) {
            require(REPLICATOR, "chemical");
            CHEMICAL_REPLICATOR.add(new Entry<>(checkTarget(idOrTag), new ChemicalReplicatorRecipe(inputAmount, uuAmount, outputAmount)));
        }

        public void removeChemical(String idOrTag) {
            require(REPLICATOR, "removeChemical");
            CHEMICAL_REPLICATOR.add(new Entry<>(checkTarget(idOrTag), null));
        }

        public void add(String idOrTag, int consumption, double generationModifier) {
            require(SOLAR_HEAT_FLUID, "add");
            SOLAR_HEAT.add(new Entry<>(checkTarget(idOrTag), new SolarHeatFluid(consumption, generationModifier)));
        }

        public void remove(String idOrTag) {
            require(SOLAR_HEAT_FLUID, "remove");
            SOLAR_HEAT.add(new Entry<>(checkTarget(idOrTag), null));
        }
    }

    @HideFromJS
    public static void postStartupEvents() {
        ITEM_REPLICATOR.clear();
        FLUID_REPLICATOR.clear();
        CHEMICAL_REPLICATOR.clear();
        SOLAR_HEAT.clear();

        for (String target : List.of(REPLICATOR, SOLAR_HEAT_FLUID)) {
            if (REGISTRY.hasListeners(target)) {
                REGISTRY.post(ScriptType.STARTUP, target, new RegistryKubeEvent(target));
            }
        }
    }

    @HideFromJS
    public static void generateData(KubeDataGenerator generator) {
        IMoreMachineDataMapTypes types = IMoreMachineDataMapTypes.INSTANCE;
        write(generator, types.itemReplicatorRecipe(), ITEM_REPLICATOR);
        write(generator, types.fluidReplicatorRecipe(), FLUID_REPLICATOR);
        write(generator, types.chemicalReplicatorRecipe(), CHEMICAL_REPLICATOR);
        write(generator, types.solarHeatFluid(), SOLAR_HEAT);
    }

    private static <R, D> void write(KubeDataGenerator generator, DataMapType<R, D> type, List<Entry<D>> entries) {
        if (entries.isEmpty()) {
            return;
        }

        generator.dataMap(type, file -> {
            for (Entry<D> entry : entries) {
                apply(file, type, entry);
            }
        });
    }

    private static <R, D> void apply(VirtualDataMapFile<R, D> file, DataMapType<R, D> type, Entry<D> entry) {
        try {
            if (entry.target.startsWith("#")) {
                TagKey<R> tag = TagKey.create(type.registryKey(), ResourceLocation.parse(entry.target.substring(1)));

                if (entry.value == null) {
                    file.removeTag(tag);
                } else {
                    file.addTag(tag, entry.value);
                }
            } else {
                ResourceLocation id = ResourceLocation.parse(entry.target);
                Holder<R> holder = file.registry.getHolder(id).orElse(null);

                if (holder == null) {
                    KubeJSInfinityExtras.LOGGER.warn("[Mekanism More Machine] Unknown {} '{}' in data map {}", type.registryKey().location(), id, type.id());
                } else if (entry.value == null) {
                    file.remove(holder);
                } else {
                    file.add(holder, entry.value);
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("[Mekanism More Machine] Failed to apply data map entry '{}' to {}", entry.target, type.id(), ex);
        }
    }
}
