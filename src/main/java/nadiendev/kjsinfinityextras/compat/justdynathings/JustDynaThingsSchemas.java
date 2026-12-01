package nadiendev.kjsinfinityextras.compat.justdynathings;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

public interface JustDynaThingsSchemas {
    RecipeKey<FluidStack> MIXER_OUTPUT = FluidStackComponent.FLUID_STACK.key("output", ComponentRole.OUTPUT);
    RecipeKey<FluidStack> MIXER_INPUT = FluidStackComponent.FLUID_STACK.key("input", ComponentRole.INPUT);
    RecipeKey<Ingredient> MIXER_CATALYST = IngredientComponent.INGREDIENT.key("catalyst", ComponentRole.INPUT);

    RecipeSchema PARADOX_MIXER = new RecipeSchema(MIXER_OUTPUT, MIXER_INPUT, MIXER_CATALYST)
        .constructor(MIXER_OUTPUT, MIXER_INPUT, MIXER_CATALYST)
        .uniqueId(MIXER_OUTPUT);

    RecipeKey<String> REFORGER_OUTPUT = BlockOrTagComponent.TYPE.key("output", ComponentRole.OUTPUT);
    RecipeKey<String> REFORGER_INPUT = BlockOrTagComponent.TYPE.key("input", ComponentRole.INPUT);
    RecipeKey<Ingredient> REFORGER_CATALYST = IngredientComponent.INGREDIENT.key("catalyst", ComponentRole.INPUT);
    RecipeKey<Integer> REFORGER_CHANCE = NumberComponent.intRange(0, 100).key("chanceToUse", ComponentRole.OTHER).optional(50).alwaysWrite().functionNames("chance", "chanceToUse");

    RecipeSchema REFORGER = new RecipeSchema(REFORGER_OUTPUT, REFORGER_INPUT, REFORGER_CATALYST, REFORGER_CHANCE)
        .constructor(REFORGER_OUTPUT, REFORGER_INPUT, REFORGER_CATALYST)
        .uniqueId(REFORGER_OUTPUT);
}
