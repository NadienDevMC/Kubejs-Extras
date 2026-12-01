package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import mekanism.api.chemical.ChemicalStack;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.ingredients.ITypedIngredient;

import java.util.Optional;

final class MekanismRecipeMakerJei {
    private MekanismRecipeMakerJei() {
    }

    static RecipeMakerJei.Dropped dropped(ITypedIngredient<?> ingredient) {
        Optional<ChemicalStack> chemical = ingredient.getIngredient(MekanismJEI.TYPE_CHEMICAL);

        if (chemical.isEmpty() || chemical.get().isEmpty()) {
            return null;
        }

        long amount = chemical.get().getAmount();
        return chemical.get().getChemicalHolder().unwrapKey()
            .map(key -> new RecipeMakerJei.Dropped(key.location().toString(), amount, true))
            .orElse(null);
    }
}
