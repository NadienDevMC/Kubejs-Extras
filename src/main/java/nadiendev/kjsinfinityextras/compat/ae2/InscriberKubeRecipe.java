package nadiendev.kjsinfinityextras.compat.ae2;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import net.minecraft.world.item.crafting.Ingredient;

public class InscriberKubeRecipe extends KubeRecipe {
    private InscriberIngredients ingredients() {
        InscriberIngredients value = getValue(AE2Schemas.INSCRIBER_INGREDIENTS);
        return value == null ? new InscriberIngredients(Ingredient.EMPTY, Ingredient.EMPTY, Ingredient.EMPTY) : value;
    }

    public InscriberKubeRecipe top(Ingredient ingredient) {
        setValue(AE2Schemas.INSCRIBER_INGREDIENTS, ingredients().withTop(ingredient));
        return this;
    }

    public InscriberKubeRecipe bottom(Ingredient ingredient) {
        setValue(AE2Schemas.INSCRIBER_INGREDIENTS, ingredients().withBottom(ingredient));
        return this;
    }

    public InscriberKubeRecipe middle(Ingredient ingredient) {
        setValue(AE2Schemas.INSCRIBER_INGREDIENTS, ingredients().withMiddle(ingredient));
        return this;
    }

    public InscriberKubeRecipe inscribe() {
        setValue(AE2Schemas.INSCRIBER_MODE, "inscribe");
        return this;
    }

    public InscriberKubeRecipe press() {
        setValue(AE2Schemas.INSCRIBER_MODE, "press");
        return this;
    }
}
