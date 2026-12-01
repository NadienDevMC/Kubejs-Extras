package nadiendev.kjsinfinityextras.compat.agritechevolved;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public interface AgritechEvolvedSchemas {
    RecipeKey<ItemStack> RESULT = ItemStackComponent.ITEM_STACK.key("result", ComponentRole.OUTPUT);
    RecipeKey<List<Ingredient>> INGREDIENTS = IngredientComponent.INGREDIENT.instance().asListOrSelf().key("ingredients", ComponentRole.INPUT);
    RecipeKey<Ingredient> TOOL = IngredientComponent.INGREDIENT.key("tool", ComponentRole.INPUT);
    RecipeKey<Integer> DURABILITY = NumberComponent.INT.min(0).key("durability_per_item", ComponentRole.OTHER).optional(1).alwaysWrite().functionNames("durability", "durabilityPerItem", "durability_per_item");
    RecipeKey<String> CATEGORY = StringComponent.STRING.key("category", ComponentRole.OTHER).optional("misc").alwaysWrite().functionNames("category");
    RecipeKey<String> GROUP = StringComponent.STRING.key("group", ComponentRole.OTHER).defaultOptional().functionNames("group");

    RecipeSchema DURABILITY_SHAPELESS = new RecipeSchema(RESULT, INGREDIENTS, TOOL, DURABILITY, CATEGORY, GROUP)
        .constructor(RESULT, INGREDIENTS, TOOL)
        .constructor(RESULT, INGREDIENTS, TOOL, DURABILITY)
        .uniqueId(RESULT);
}
