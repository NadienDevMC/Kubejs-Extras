package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import igentuman.nc.content.fuel.FuelDef;

public class FuelBuilder {
    public final FuelDef def;
    public final NCRadiation.Values radiation = new NCRadiation.Values();
    boolean recipes = true;

    public FuelBuilder(String group, String name) {
        this.def = new FuelDef(group, name, 240, 50, 102, 240, 100);
    }

    public FuelBuilder forgeEnergy(int forgeEnergy) {
        def.forgeEnergy(forgeEnergy);
        return this;
    }

    public FuelBuilder energy(int forgeEnergy) {
        return forgeEnergy(forgeEnergy);
    }

    public FuelBuilder heat(double heat) {
        def.heat(heat);
        return this;
    }

    public FuelBuilder criticality(int criticality) {
        def.criticality(criticality);
        return this;
    }

    public FuelBuilder depletion(int depletion) {
        def.depletion(depletion);
        return this;
    }

    public FuelBuilder efficiency(int efficiency) {
        def.efficiency(efficiency);
        return this;
    }

    public FuelBuilder isotopes(int first, int second) {
        def.isotopes(first, second);
        return this;
    }

    public FuelBuilder recipeModifiers(double time, double power, double radiation) {
        def.recipeModifiers(time, power, radiation);
        return this;
    }

    public FuelBuilder noRecipes() {
        this.recipes = false;
        return this;
    }

    public FuelBuilder radioactive(boolean radioactive) {
        radiation.radioactive(radioactive);
        return this;
    }

    public FuelBuilder radiation(String isotope, double atoms) {
        radiation.radiation(isotope, atoms);
        return this;
    }
}
