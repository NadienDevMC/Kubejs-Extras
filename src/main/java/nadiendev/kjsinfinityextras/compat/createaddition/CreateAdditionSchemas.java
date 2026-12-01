package nadiendev.kjsinfinityextras.compat.createaddition;

import com.simibubi.create.foundation.codec.CreateCodecs;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.util.IntBounds;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

public interface CreateAdditionSchemas {
    RecipeComponent<SizedFluidIngredient> CREATE_FLUID = SizedFluidIngredientComponent.FLAT.instance().withCodec(CreateCodecs.FLAT_SIZED_FLUID_INGREDIENT_WITH_TYPE);

    RecipeComponent<List<ItemStack>> ITEM_RESULTS = ItemStackComponent.ITEM_STACK.instance().asListOrSelf();
    RecipeComponent<List<Ingredient>> ITEM_INGREDIENTS = IngredientComponent.INGREDIENT.instance().asListOrSelf();

    RecipeKey<List<ItemStack>> ROLLING_RESULTS = ITEM_RESULTS.key("results", ComponentRole.OUTPUT);
    RecipeKey<List<Ingredient>> ROLLING_INGREDIENTS = ITEM_INGREDIENTS.key("ingredients", ComponentRole.INPUT);

    RecipeSchema ROLLING = new RecipeSchema(ROLLING_RESULTS, ROLLING_INGREDIENTS)
        .constructor(ROLLING_RESULTS, ROLLING_INGREDIENTS)
        .uniqueId(ROLLING_RESULTS);

    RecipeKey<List<ItemStack>> CHARGING_RESULTS = ITEM_RESULTS.key("results", ComponentRole.OUTPUT);
    RecipeKey<List<Ingredient>> CHARGING_INGREDIENTS = ITEM_INGREDIENTS.key("ingredients", ComponentRole.INPUT);
    RecipeKey<Integer> CHARGING_ENERGY = NumberComponent.INT.min(1).key("energy", ComponentRole.OTHER).optional(4000).alwaysWrite().functionNames("energy");
    RecipeKey<Integer> CHARGING_MAX_RATE = NumberComponent.INT.min(1).key("max_charge_rate", ComponentRole.OTHER).optional(200).alwaysWrite().functionNames("maxChargeRate", "max_charge_rate", "chargeRate");

    RecipeSchema CHARGING = new RecipeSchema(CHARGING_RESULTS, CHARGING_INGREDIENTS, CHARGING_ENERGY, CHARGING_MAX_RATE)
        .constructor(CHARGING_RESULTS, CHARGING_INGREDIENTS)
        .constructor(CHARGING_RESULTS, CHARGING_INGREDIENTS, CHARGING_ENERGY)
        .constructor(CHARGING_RESULTS, CHARGING_INGREDIENTS, CHARGING_ENERGY, CHARGING_MAX_RATE)
        .uniqueId(CHARGING_RESULTS);

    RecipeKey<List<SizedFluidIngredient>> BURNING_INGREDIENTS = CREATE_FLUID.asListOrSelf().key("ingredients", ComponentRole.INPUT);
    RecipeKey<Integer> BURNING_TIME = NumberComponent.INT.min(1).key("burn_time", ComponentRole.OTHER).optional(12000).alwaysWrite().functionNames("burnTime", "burn_time", "time");
    RecipeKey<Boolean> BURNING_SUPERHEATED = BooleanComponent.BOOLEAN.key("superheated", ComponentRole.OTHER).optional(false).functionNames("superheated");

    RecipeKey<List<ItemStack>> BURNING_RESULTS = ItemStackComponent.ITEM_STACK.instance().asListOrSelf().withBounds(IntBounds.OPTIONAL).key("results", ComponentRole.OUTPUT).optional(List.of()).alwaysWrite().noFunctions();

    RecipeSchema LIQUID_BURNING = new RecipeSchema(BURNING_INGREDIENTS, BURNING_TIME, BURNING_SUPERHEATED, BURNING_RESULTS)
        .constructor(BURNING_INGREDIENTS)
        .constructor(BURNING_INGREDIENTS, BURNING_TIME)
        .constructor(BURNING_INGREDIENTS, BURNING_TIME, BURNING_SUPERHEATED)
        .uniqueId(BURNING_INGREDIENTS);
}
