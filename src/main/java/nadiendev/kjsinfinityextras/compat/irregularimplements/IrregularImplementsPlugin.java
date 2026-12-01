package nadiendev.kjsinfinityextras.compat.irregularimplements;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.util.IntBounds;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class IrregularImplementsPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "irregular_implements";

    static final RecipeKey<ItemStack> OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("output");
    static final RecipeKey<Ingredient> CENTER = IngredientComponent.INGREDIENT.inputKey("center_ingredient");
    static final RecipeKey<List<Ingredient>> OUTER = IngredientComponent.INGREDIENT.instance().asList()
        .withBounds(new IntBounds(1, 3))
        .inputKey("outer_ingredients");

    static final RecipeSchema IMBUING = new RecipeSchema(OUTPUT, CENTER, OUTER)
        .constructor(OUTPUT, CENTER, OUTER)
        .uniqueId(OUTPUT);

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        registry.namespace(MOD_ID).register("imbuing", IMBUING);
    }
}
