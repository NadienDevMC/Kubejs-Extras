package nadiendev.kjsinfinityextras.compat.masterfulbotany;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.rhino.Context;
import velrondevs.masterfulbotany.common.crafting.RuneRitualRecipe.RunePosition;

import java.util.ArrayList;
import java.util.List;

public class RuneRitualKubeRecipe extends KubeRecipe {
    public RuneRitualKubeRecipe rune(Context cx, Object rune, int x, int z) {
        return addRune(cx, rune, x, z, false);
    }

    public RuneRitualKubeRecipe consumedRune(Context cx, Object rune, int x, int z) {
        return addRune(cx, rune, x, z, true);
    }

    public RuneRitualKubeRecipe runeRing(Context cx, Object rune, int x, int z) {
        addRune(cx, rune, x, z, false);
        addRune(cx, rune, -x, -z, false);
        addRune(cx, rune, -z, x, false);
        return addRune(cx, rune, z, -x, false);
    }

    private RuneRitualKubeRecipe addRune(Context cx, Object rune, int x, int z, boolean consume) {
        List<RunePosition> current = getValue(MasterfulBotanySchemas.RUNES);
        List<RunePosition> runes = current == null ? new ArrayList<>() : new ArrayList<>(current);
        runes.add(RunePositionComponent.create(new RecipeScriptContext.Impl(cx, this), rune, x, z, consume));
        setValue(MasterfulBotanySchemas.RUNES, runes);
        return this;
    }
}
