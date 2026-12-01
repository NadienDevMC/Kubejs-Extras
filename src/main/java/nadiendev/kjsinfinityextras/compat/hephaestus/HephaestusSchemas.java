package nadiendev.kjsinfinityextras.compat.hephaestus;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public interface HephaestusSchemas {
    RecipeComponent<FluidStack> FLUID = FluidStackComponent.FLUID_STACK.instance();
    RecipeComponent<ItemStack> CAST_RESULT = new IdCountItemComponent("count");

    RecipeKey<Integer> TEMPERATURE = NumberComponent.INT.min(0).otherKey("temperature").optional(800).alwaysWrite().functionNames("temperature", "temp");
    RecipeKey<Ingredient> CAST = IngredientComponent.OPTIONAL_INGREDIENT.inputKey("cast").optional(Ingredient.EMPTY).functionNames("cast");

    RecipeKey<FluidStack> MELTING_RESULT = FLUID.outputKey("result");

    RecipeKey<Ingredient> MELTING_INGREDIENT = IngredientComponent.OPTIONAL_INGREDIENT.inputKey("ingredient");
    RecipeKey<FluidStack> MELTING_FUEL = FLUID.inputKey("fuel").optional(type -> new FluidStack(Fluids.LAVA, 50)).alwaysWrite().functionNames("fuel");
    RecipeKey<Integer> MELTING_TIME = NumberComponent.INT.min(1).otherKey("time").optional(100).alwaysWrite().functionNames("time");

    RecipeKey<Boolean> DAMAGEABLE = BooleanComponent.BOOLEAN.otherKey("damageable").optional(false).functionNames("damageable");

    RecipeSchema MELTING = new RecipeSchema(MELTING_RESULT, MELTING_INGREDIENT, MELTING_FUEL, TEMPERATURE, MELTING_TIME, DAMAGEABLE)
        .constructor(MELTING_RESULT, MELTING_INGREDIENT)
        .constructor(MELTING_RESULT, MELTING_INGREDIENT, TEMPERATURE)
        .constructor(MELTING_RESULT, MELTING_INGREDIENT, TEMPERATURE, MELTING_TIME)
        .uniqueId(MELTING_INGREDIENT);

    RecipeKey<FluidStack> ALLOY_OUTPUT = FLUID.outputKey("output");
    RecipeKey<List<FluidStack>> ALLOY_INPUTS = FLUID.asList().inputKey("inputs");

    RecipeSchema ALLOYING = new RecipeSchema(ALLOY_OUTPUT, ALLOY_INPUTS, TEMPERATURE)
        .constructor(ALLOY_OUTPUT, ALLOY_INPUTS)
        .constructor(ALLOY_OUTPUT, ALLOY_INPUTS, TEMPERATURE)
        .uniqueId(ALLOY_OUTPUT);

    RecipeKey<ItemStack> CAST_RESULT_KEY = CAST_RESULT.outputKey("result");
    RecipeKey<FluidStack> TABLE_FLUID = FLUID.inputKey("fluid");
    RecipeKey<Boolean> CAST_CONSUMED = BooleanComponent.BOOLEAN.otherKey("cast_consumed").optional(false).functionNames("castConsumed", "consumeCast");
    RecipeKey<Integer> COOLING_TIME = NumberComponent.INT.min(1).otherKey("cooling_time").optional(60).alwaysWrite().functionNames("coolingTime", "time");

    RecipeSchema CASTING_TABLE = new RecipeSchema(CAST_RESULT_KEY, TABLE_FLUID, CAST, CAST_CONSUMED, COOLING_TIME)
        .constructor(CAST_RESULT_KEY, TABLE_FLUID)
        .constructor(CAST_RESULT_KEY, TABLE_FLUID, CAST)
        .constructor(CAST_RESULT_KEY, TABLE_FLUID, CAST, COOLING_TIME)
        .uniqueId(CAST_RESULT_KEY);

    RecipeKey<FluidStack> BASIN_INPUT = FLUID.inputKey("input");
    RecipeKey<Integer> BASIN_TIME = NumberComponent.INT.min(1).otherKey("time").optional(200).alwaysWrite().functionNames("time", "coolingTime");

    RecipeSchema CASTING_BASIN = new RecipeSchema(CAST_RESULT_KEY, BASIN_INPUT, CAST, BASIN_TIME)
        .constructor(CAST_RESULT_KEY, BASIN_INPUT)
        .constructor(CAST_RESULT_KEY, BASIN_INPUT, BASIN_TIME)
        .uniqueId(CAST_RESULT_KEY);

    RecipeKey<FluidStack> ENTITY_RESULT = FLUID.outputKey("result");
    RecipeKey<String> ENTITY = StringComponent.ID.otherKey("entity");
    RecipeKey<Integer> ENTITY_DAMAGE = NumberComponent.INT.min(0).otherKey("damage").optional(2).functionNames("damage");

    RecipeSchema ENTITY_MELTING = new RecipeSchema(ENTITY_RESULT, ENTITY, ENTITY_DAMAGE)
        .constructor(ENTITY_RESULT, ENTITY)
        .constructor(ENTITY_RESULT, ENTITY, ENTITY_DAMAGE)
        .uniqueId(ENTITY);
}
