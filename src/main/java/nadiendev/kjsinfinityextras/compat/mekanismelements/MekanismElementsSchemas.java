package nadiendev.kjsinfinityextras.compat.mekanismelements;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import nadiendev.kjsinfinityextras.compat.mekanismcommon.MekanismChemicalComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public interface MekanismElementsSchemas {
    RecipeKey<ChemicalStack> ADSORPTION_OUTPUT = MekanismChemicalComponents.CHEMICAL_STACK.outputKey("output");
    RecipeKey<SizedIngredient> ADSORPTION_ITEM_INPUT = SizedIngredientComponent.FLAT.inputKey("item_input");
    RecipeKey<SizedFluidIngredient> ADSORPTION_FLUID_INPUT = SizedFluidIngredientComponent.FLAT.inputKey("fluid_input");

    RecipeSchema ADSORPTION = new RecipeSchema(ADSORPTION_OUTPUT, ADSORPTION_ITEM_INPUT, ADSORPTION_FLUID_INPUT)
        .constructor(ADSORPTION_OUTPUT, ADSORPTION_ITEM_INPUT, ADSORPTION_FLUID_INPUT)
        .uniqueId(ADSORPTION_OUTPUT);

    RecipeKey<ItemStack> DEMOLITION_MAIN_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("main_output");
    RecipeKey<ItemStack> DEMOLITION_SECONDARY_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("secondary_output");
    RecipeKey<SizedIngredient> DEMOLITION_ITEM_INPUT = SizedIngredientComponent.FLAT.inputKey("item_input");
    RecipeKey<ChemicalStackIngredient> DEMOLITION_CHEMICAL_INPUT = MekanismChemicalComponents.CHEMICAL_STACK_INGREDIENT.inputKey("chemical_input");

    RecipeSchema CHEMICAL_DEMOLITION = new RecipeSchema(DEMOLITION_MAIN_OUTPUT, DEMOLITION_SECONDARY_OUTPUT, DEMOLITION_ITEM_INPUT, DEMOLITION_CHEMICAL_INPUT)
        .constructor(DEMOLITION_MAIN_OUTPUT, DEMOLITION_SECONDARY_OUTPUT, DEMOLITION_ITEM_INPUT, DEMOLITION_CHEMICAL_INPUT)
        .uniqueId(DEMOLITION_MAIN_OUTPUT);

    RecipeKey<ItemStack> REPROCESSING_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("output");
    RecipeKey<SizedIngredient> REPROCESSING_ITEM_INPUT = SizedIngredientComponent.FLAT.inputKey("item_input");
    RecipeKey<ChemicalStackIngredient> REPROCESSING_CHEMICAL_INPUT = MekanismChemicalComponents.CHEMICAL_STACK_INGREDIENT.inputKey("chemical_input");

    RecipeSchema INFINITY_ORE_REPROCESSING = new RecipeSchema(REPROCESSING_OUTPUT, REPROCESSING_ITEM_INPUT, REPROCESSING_CHEMICAL_INPUT)
        .constructor(REPROCESSING_OUTPUT, REPROCESSING_ITEM_INPUT, REPROCESSING_CHEMICAL_INPUT)
        .uniqueId(REPROCESSING_OUTPUT);

    RecipeKey<ChemicalStack> IRRADIATING_OUTPUT = MekanismChemicalComponents.CHEMICAL_STACK.outputKey("output");
    RecipeKey<SizedIngredient> IRRADIATING_ITEM_INPUT = SizedIngredientComponent.FLAT.inputKey("item_input");
    RecipeKey<ChemicalStackIngredient> IRRADIATING_CHEMICAL_INPUT = MekanismChemicalComponents.CHEMICAL_STACK_INGREDIENT.inputKey("chemical_input");

    RecipeSchema RADIATION_IRRADIATING = new RecipeSchema(IRRADIATING_OUTPUT, IRRADIATING_ITEM_INPUT, IRRADIATING_CHEMICAL_INPUT)
        .constructor(IRRADIATING_OUTPUT, IRRADIATING_ITEM_INPUT, IRRADIATING_CHEMICAL_INPUT)
        .uniqueId(IRRADIATING_OUTPUT);
}
