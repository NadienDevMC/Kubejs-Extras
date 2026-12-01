package nadiendev.kjsinfinityextras.compat.mekmm;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import nadiendev.kjsinfinityextras.compat.mekanismcommon.MekanismChemicalComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

public interface MoreMachineSchemas {
    RecipeKey<ItemStack> PLANTING_MAIN_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("main_output");
    RecipeKey<SizedIngredient> PLANTING_ITEM_INPUT = SizedIngredientComponent.FLAT.inputKey("item_input");
    RecipeKey<ChemicalStackIngredient> PLANTING_CHEMICAL_INPUT = MekanismChemicalComponents.CHEMICAL_STACK_INGREDIENT.inputKey("chemical_input");
    RecipeKey<ItemStack> PLANTING_SECONDARY_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("secondary_output").defaultOptional();
    RecipeKey<Double> PLANTING_SECONDARY_CHANCE = NumberComponent.doubleRange(0.0, 1.0).otherKey("secondary_chance").defaultOptional();
    RecipeKey<Boolean> PLANTING_PER_TICK_USAGE = BooleanComponent.BOOLEAN.otherKey("per_tick_usage").optional(Boolean.TRUE).alwaysWrite();

    RecipeSchema PLANTING = new RecipeSchema(
        PLANTING_MAIN_OUTPUT, PLANTING_ITEM_INPUT, PLANTING_CHEMICAL_INPUT,
        PLANTING_SECONDARY_OUTPUT, PLANTING_SECONDARY_CHANCE, PLANTING_PER_TICK_USAGE
    )
        .constructor(PLANTING_MAIN_OUTPUT, PLANTING_ITEM_INPUT, PLANTING_CHEMICAL_INPUT)
        .constructor(PLANTING_MAIN_OUTPUT, PLANTING_ITEM_INPUT, PLANTING_CHEMICAL_INPUT, PLANTING_SECONDARY_OUTPUT, PLANTING_SECONDARY_CHANCE)
        .uniqueId(PLANTING_MAIN_OUTPUT);

    RecipeKey<ItemStack> RECYCLER_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("output");
    RecipeKey<SizedIngredient> RECYCLER_INPUT = SizedIngredientComponent.FLAT.inputKey("input");
    RecipeKey<Double> RECYCLER_CHANCE = NumberComponent.doubleRange(0.0, 1.0).otherKey("chance").optional(1.0).alwaysWrite();

    RecipeSchema RECYCLER = new RecipeSchema(RECYCLER_OUTPUT, RECYCLER_INPUT, RECYCLER_CHANCE)
        .constructor(RECYCLER_OUTPUT, RECYCLER_INPUT)
        .constructor(RECYCLER_OUTPUT, RECYCLER_INPUT, RECYCLER_CHANCE)
        .uniqueId(RECYCLER_OUTPUT);

    RecipeKey<ItemStack> STAMPER_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("output");
    RecipeKey<SizedIngredient> STAMPER_INPUT = SizedIngredientComponent.FLAT.inputKey("input");
    RecipeKey<SizedIngredient> STAMPER_MOLD = SizedIngredientComponent.FLAT.inputKey("mold");

    RecipeSchema STAMPER = new RecipeSchema(STAMPER_OUTPUT, STAMPER_INPUT, STAMPER_MOLD)
        .constructor(STAMPER_OUTPUT, STAMPER_INPUT, STAMPER_MOLD)
        .uniqueId(STAMPER_OUTPUT);

    RecipeKey<ItemStack> ITEM_TO_ITEM_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("output");
    RecipeKey<SizedIngredient> ITEM_TO_ITEM_INPUT = SizedIngredientComponent.FLAT.inputKey("input");

    RecipeSchema ITEM_TO_ITEM = new RecipeSchema(ITEM_TO_ITEM_OUTPUT, ITEM_TO_ITEM_INPUT)
        .constructor(ITEM_TO_ITEM_OUTPUT, ITEM_TO_ITEM_INPUT)
        .uniqueId(ITEM_TO_ITEM_OUTPUT);

    RecipeKey<ItemStack> PRESSING_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("output");
    RecipeKey<SizedIngredient> PRESSING_PRIMARY = SizedIngredientComponent.FLAT.inputKey("primary_input");
    RecipeKey<SizedIngredient> PRESSING_SECONDARY = SizedIngredientComponent.FLAT.inputKey("secondary_input");
    RecipeKey<SizedIngredient> PRESSING_TERTIARY = SizedIngredientComponent.FLAT.inputKey("tertiary_input");

    RecipeSchema PRESSING = new RecipeSchema(PRESSING_OUTPUT, PRESSING_PRIMARY, PRESSING_SECONDARY, PRESSING_TERTIARY)
        .constructor(PRESSING_OUTPUT, PRESSING_PRIMARY, PRESSING_SECONDARY, PRESSING_TERTIARY)
        .uniqueId(PRESSING_OUTPUT);
}
