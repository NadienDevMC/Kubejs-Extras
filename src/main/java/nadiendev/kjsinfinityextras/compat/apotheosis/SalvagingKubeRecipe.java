package nadiendev.kjsinfinityextras.compat.apotheosis;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.Context;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingRecipe.OutputData;

import java.util.ArrayList;
import java.util.List;

public class SalvagingKubeRecipe extends KubeRecipe {
    public SalvagingKubeRecipe output(Context cx, Object item, int min, int max) {
        List<OutputData> current = getValue(ApotheosisSchemas.SALVAGE_OUTPUTS);
        List<OutputData> outputs = current == null ? new ArrayList<>() : new ArrayList<>(current);
        outputs.add(SalvageOutputComponent.create(new RecipeScriptContext.Impl(cx, this), item, min, max));
        setValue(ApotheosisSchemas.SALVAGE_OUTPUTS, outputs);
        return this;
    }

    public SalvagingKubeRecipe output(Context cx, Object item, int count) {
        return output(cx, item, count, count);
    }

    @Override
    public void serialize() {
        if (newRecipe) {
            List<OutputData> outputs = getValue(ApotheosisSchemas.SALVAGE_OUTPUTS);

            if (outputs == null || outputs.isEmpty()) {
                ConsoleJS.SERVER.error("apotheosis:salvaging: the recipe has no outputs, add them with .output(item, min, max)", sourceLine, null, null);
            }
        }

        super.serialize();
    }
}
