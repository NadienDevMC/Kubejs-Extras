package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import igentuman.nc.api.multiblock.part.HeatSinkDef;
import igentuman.nc.content.fuel.FuelDef;
import igentuman.nc.setup.entries.FissionFuel;
import igentuman.nc.setup.entries.FissionReactor;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class NCRegistryKubeEvent implements KubeEvent {
    private final NCCategory category;
    private final List<Object> created = new ArrayList<>();

    public NCRegistryKubeEvent(NCCategory category) {
        this.category = category;
    }

    private static ResourceLocation id(String name) {
        return name.indexOf(':') >= 0 ? ResourceLocation.parse(name) : ResourceLocation.fromNamespaceAndPath("kubejs", name);
    }

    public Object create(String name) {
        Object builder = switch (category) {
            case PLATES -> NCItemBuilder.plate(id(name));
            case RODS -> NCItemBuilder.rod(id(name));
            case GEARS -> NCItemBuilder.gear(id(name));
            case RADIOACTIVE -> NCItemBuilder.radioactiveItem(id(name));
            case HEAT_SINKS -> new HeatSinkBuilder(name);
            case COOLERS -> new CoolerBlockBuilder(id(name));
            case FLUIDS -> new NCFluidBuilder(id(name));
            case COOLANTS -> new CoolantBuilder(id(name));
            case FUELS -> throw new IllegalArgumentException("Fuels need a group and a name: event.create('uranium', 'leu-235')");
        };
        created.add(builder);
        return builder;
    }

    public Object create(String group, String name) {
        if (category != NCCategory.FUELS) {
            throw new IllegalArgumentException("create(group, name) is only for NuclearcraftEvents.registry('fuels')");
        }

        FuelBuilder builder = new FuelBuilder(group, name);
        created.add(builder);
        return builder;
    }

    public void remove(String name) {
        require(NCCategory.HEAT_SINKS);
        FissionReactor.remove(name.endsWith("_heat_sink") ? name.substring(0, name.length() - "_heat_sink".length()) : name);
    }

    public void remove(String group, String name) {
        require(NCCategory.FUELS);
        FissionFuel.remove(group, name);
    }

    public void modify(String name, Consumer<HeatSinkDef> consumer) {
        require(NCCategory.HEAT_SINKS);
        FissionReactor.override(name.endsWith("_heat_sink") ? name.substring(0, name.length() - "_heat_sink".length()) : name, consumer);
    }

    public void modify(String group, String name, Consumer<FuelDef> consumer) {
        require(NCCategory.FUELS);
        FissionFuel.override(group, name, consumer);
    }

    public void bindItem(String target, String isotope, double atoms) {
        bind("item", target, isotope, atoms);
    }

    public void bindBlock(String target, String isotope, double atoms) {
        bind("block", target, isotope, atoms);
    }

    public void bindFluid(String target, String isotope, double atoms) {
        bind("fluid", target, isotope, atoms);
    }

    private void bind(String type, String target, String isotope, double atoms) {
        NCRadiation.Values values = new NCRadiation.Values();
        values.radiation(isotope, atoms);
        NCRadiation.bind(type, target, values.map());
    }

    private void require(NCCategory expected) {
        if (category != expected) {
            throw new IllegalStateException("This method belongs to NuclearcraftEvents.registry('" + expected.names.getFirst() + "')");
        }
    }

    @HideFromJS
    public void finish() {
        for (Object object : created) {
            try {
                if (object instanceof NCItemBuilder item) {
                    NCContent.addBuilder(Registries.ITEM, item);
                } else if (object instanceof CoolerBlockBuilder cooler) {
                    NCContent.addBuilder(Registries.BLOCK, cooler);
                } else if (object instanceof NCFluidBuilder fluid) {
                    NCContent.addBuilder(Registries.FLUID, fluid);
                } else if (object instanceof HeatSinkBuilder heatSink) {
                    NCContent.registerHeatSink(heatSink);
                } else if (object instanceof FuelBuilder fuel) {
                    NCContent.registerFuel(fuel);
                } else if (object instanceof CoolantBuilder coolant) {
                    if (coolant.cold != null) {
                        NCContent.addBuilder(Registries.FLUID, coolant.cold);
                    }
                    if (coolant.hot != null) {
                        NCContent.addBuilder(Registries.FLUID, coolant.hot);
                    }
                    NCContent.COOLANTS.add(coolant);
                }
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("[NuclearCraft] Failed to register {} from NuclearcraftEvents.registry('{}')", object, category.names.getFirst(), ex);
            }
        }
    }

    public List<Object> getCreated() {
        return List.copyOf(created);
    }
}
