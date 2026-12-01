package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import igentuman.nc.api.multiblock.part.HeatSinkDef;

import java.util.List;

public class HeatSinkBuilder {
    public static final String DEFAULT_TEXTURE = "nuclearcraft:block/heat_sink/iron";

    public final String name;
    public final NCRadiation.Values radiation = new NCRadiation.Values();
    double heat = 100;
    String[] rules = new String[0];
    String texture;
    String displayName;

    public HeatSinkBuilder(String name) {
        String clean = name.indexOf(':') >= 0 ? name.substring(name.indexOf(':') + 1) : name;

        if (clean.endsWith("_heat_sink")) {
            clean = clean.substring(0, clean.length() - "_heat_sink".length());
        }

        this.name = clean;
    }

    public HeatSinkBuilder heat(double heat) {
        this.heat = heat;
        return this;
    }

    public HeatSinkBuilder rules(String... rules) {
        this.rules = rules;
        return this;
    }

    public HeatSinkBuilder texture(String texture) {
        this.texture = texture;
        return this;
    }

    public HeatSinkBuilder displayName(String displayName) {
        this.displayName = displayName;
        return this;
    }

    public HeatSinkBuilder radioactive(boolean radioactive) {
        radiation.radioactive(radioactive);
        return this;
    }

    public HeatSinkBuilder radiation(String isotope, double atoms) {
        radiation.radiation(isotope, atoms);
        return this;
    }

    public String blockId() {
        return "nuclearcraft:" + name + "_heat_sink";
    }

    HeatSinkDef toDef() {
        return new HeatSinkDef(name).heat(heat).rules(List.of(rules).toArray(String[]::new));
    }
}
