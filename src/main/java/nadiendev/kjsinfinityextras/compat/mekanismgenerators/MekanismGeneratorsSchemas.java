package nadiendev.kjsinfinityextras.compat.mekanismgenerators;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.mekanismcommon.MekanismChemicalComponents;

public interface MekanismGeneratorsSchemas {
    RecipeKey<ChemicalStack> FISSION_OUTPUT = MekanismChemicalComponents.CHEMICAL_STACK.outputKey("output");
    RecipeKey<ChemicalStackIngredient> FISSION_INPUT = MekanismChemicalComponents.CHEMICAL_STACK_INGREDIENT.inputKey("input");
    RecipeKey<Double> FISSION_HEAT = NumberComponent.doubleRange(0.0, Double.MAX_VALUE).otherKey("heat").defaultOptional().noFunctions();

    RecipeSchema FISSION = new RecipeSchema(FISSION_OUTPUT, FISSION_INPUT, FISSION_HEAT)
        .constructor(FISSION_OUTPUT, FISSION_INPUT)
        .typeOverride(KubeJSInfinityExtras.id("fission_fuel"))
        .factory(new KubeRecipeFactory(KubeJSInfinityExtras.id("mekanismgenerators_fission"), FissionKubeRecipe.class, FissionKubeRecipe::new))
        .uniqueId(FISSION_INPUT);

    RecipeKey<ChemicalStack> FUSION_FUEL = MekanismChemicalComponents.CHEMICAL_STACK.inputKey("fuel");
    RecipeKey<ChemicalStack> FUSION_SECOND_FUEL = MekanismChemicalComponents.CHEMICAL_STACK.inputKey("second_fuel").defaultOptional().noFunctions();
    RecipeKey<Double> FUSION_ENERGY = NumberComponent.doubleRange(0.0, Double.MAX_VALUE).otherKey("energy").optional(1.0).noFunctions();

    RecipeSchema FUSION = new RecipeSchema(FUSION_FUEL, FUSION_SECOND_FUEL, FUSION_ENERGY)
        .constructor(FUSION_FUEL)
        .typeOverride(KubeJSInfinityExtras.id("fusion_fuel"))
        .factory(new KubeRecipeFactory(KubeJSInfinityExtras.id("mekanismgenerators_fusion"), FusionKubeRecipe.class, FusionKubeRecipe::new))
        .uniqueId(FUSION_FUEL);
}
