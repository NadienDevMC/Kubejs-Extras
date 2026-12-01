package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import java.util.List;

public enum NCCategory {
    PLATES("plates", "plate"),
    RODS("rods", "rod"),
    GEARS("gears", "gear"),
    RADIOACTIVE("radioactive", "radioactive_items", "radiactive"),
    HEAT_SINKS("heat_sinks", "heat_sink", "heatsinks", "heats"),
    COOLERS("coolers", "cooler"),
    FUELS("fuels", "fuel"),
    FLUIDS("fluids", "fluid"),
    COOLANTS("coolants", "coolant", "refrigerants", "refrigerant", "collants");

    public final List<String> names;

    NCCategory(String... names) {
        this.names = List.of(names);
    }
}
