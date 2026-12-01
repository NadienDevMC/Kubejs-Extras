package nadiendev.kjsinfinityextras.compat.mekanismgenerators;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.Context;
import nadiendev.kjsinfinityextras.compat.mekanismcommon.MekanismChemicalParsing;

public class FusionKubeRecipe extends KubeRecipe {
    private void error(String message) {
        ConsoleJS.SERVER.error("mekanismgenerators:fusion: " + message, sourceLine, null, null);
    }

    public FusionKubeRecipe energy(double multiplier) {
        if (Double.isNaN(multiplier) || Double.isInfinite(multiplier) || multiplier < 0.0) {
            error(".energy() needs a number >= 0, got " + multiplier);
            return this;
        }

        setValue(MekanismGeneratorsSchemas.FUSION_ENERGY, multiplier);
        return this;
    }

    public FusionKubeRecipe secondFuel(Context cx, Object chemical) {
        try {
            setValue(MekanismGeneratorsSchemas.FUSION_SECOND_FUEL, MekanismChemicalParsing.stack(cx, chemical));
        } catch (Exception ex) {
            error(".secondFuel(" + chemical + "): " + ex.getMessage());
        }

        return this;
    }
}
