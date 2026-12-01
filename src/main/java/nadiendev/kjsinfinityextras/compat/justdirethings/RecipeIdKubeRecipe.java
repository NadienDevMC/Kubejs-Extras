package nadiendev.kjsinfinityextras.compat.justdirethings;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;

public class RecipeIdKubeRecipe extends KubeRecipe {
    @Override
    public void serialize() {
        super.serialize();
        json.addProperty("id", getOrCreateId().toString());
    }
}
