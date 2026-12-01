package nadiendev.kjsinfinityextras.compat.mekanismgenerators;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.script.ConsoleJS;

public class FissionKubeRecipe extends KubeRecipe {
    public FissionKubeRecipe heat(double heat) {
        if (Double.isNaN(heat) || Double.isInfinite(heat) || heat < 0.0) {
            ConsoleJS.SERVER.error("mekanismgenerators:fission: .heat() needs a number >= 0, got " + heat, sourceLine, null, null);
            return this;
        }

        setValue(MekanismGeneratorsSchemas.FISSION_HEAT, heat);
        return this;
    }
}
