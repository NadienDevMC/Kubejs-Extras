package nadiendev.kjsinfinityextras.compat.ae2;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BlockComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import java.util.List;

public interface AE2Schemas {
    RecipeKey<ItemStack> RESULT = ItemStackComponent.ITEM_STACK.outputKey("result");
    RecipeKey<List<Ingredient>> INGREDIENTS = IngredientComponent.INGREDIENT.instance().asList().inputKey("ingredients");

    RecipeKey<InscriberIngredients> INSCRIBER_INGREDIENTS = InscriberIngredientsComponent.TYPE.instance().inputKey("ingredients");

    RecipeKey<String> INSCRIBER_MODE = StringComponent.STRING.instance().otherKey("mode").optional("inscribe").alwaysWrite().functionNames("mode");

    RecipeSchema INSCRIBER = new RecipeSchema(RESULT, INSCRIBER_INGREDIENTS, INSCRIBER_MODE)
        .factory(new KubeRecipeFactory(KubeJSInfinityExtras.id("ae2_inscriber"), InscriberKubeRecipe.class, InscriberKubeRecipe::new))
        .constructor(RESULT, INSCRIBER_INGREDIENTS)
        .constructor(RESULT, INSCRIBER_INGREDIENTS, INSCRIBER_MODE)
        .uniqueId(RESULT);

    RecipeKey<Ingredient> CHARGER_INGREDIENT = IngredientComponent.INGREDIENT.inputKey("ingredient");

    RecipeSchema CHARGER = new RecipeSchema(RESULT, CHARGER_INGREDIENT)
        .uniqueId(RESULT);

    RecipeKey<JsonObject> TRANSFORM_CIRCUMSTANCE = JsonObjectComponent.TYPE.instance().otherKey("circumstance")
        .optional(type -> {
            JsonObject water = new JsonObject();
            water.addProperty("type", "fluid");
            water.addProperty("tag", "minecraft:water");
            return water;
        })
        .noFunctions();

    RecipeSchema TRANSFORM = new RecipeSchema(RESULT, INGREDIENTS, TRANSFORM_CIRCUMSTANCE)
        .factory(new KubeRecipeFactory(KubeJSInfinityExtras.id("ae2_transform"), TransformKubeRecipe.class, TransformKubeRecipe::new))
        .constructor(RESULT, INGREDIENTS)
        .uniqueId(RESULT);

    RecipeKey<String> ENTROPY_MODE = StringComponent.STRING.instance().otherKey("mode").optional("heat").alwaysWrite().functionNames("mode");
    RecipeKey<JsonObject> ENTROPY_INPUT = JsonObjectComponent.TYPE.instance().inputKey("input").noFunctions();
    RecipeKey<JsonObject> ENTROPY_OUTPUT = JsonObjectComponent.TYPE.instance().outputKey("output")
        .optional(type -> new JsonObject())
        .alwaysWrite()
        .noFunctions();

    RecipeSchema ENTROPY = new RecipeSchema(ENTROPY_INPUT, ENTROPY_OUTPUT, ENTROPY_MODE)
        .factory(new KubeRecipeFactory(KubeJSInfinityExtras.id("ae2_entropy"), EntropyKubeRecipe.class, EntropyKubeRecipe::new))
        .constructor(ENTROPY_INPUT)
        .constructor(ENTROPY_OUTPUT, ENTROPY_INPUT);

    RecipeKey<Ingredient> MATTER_CANNON_AMMO = IngredientComponent.INGREDIENT.inputKey("ammo");

    RecipeKey<Float> MATTER_CANNON_WEIGHT = NumberComponent.FLOAT.otherKey("weight").optional(32F).alwaysWrite().functionNames("weight");

    RecipeSchema MATTER_CANNON = new RecipeSchema(MATTER_CANNON_AMMO, MATTER_CANNON_WEIGHT)
        .constructor(MATTER_CANNON_AMMO)
        .constructor(MATTER_CANNON_AMMO, MATTER_CANNON_WEIGHT)
        .uniqueId(MATTER_CANNON_AMMO);

    RecipeSchema QUARTZ_CUTTING = new RecipeSchema(RESULT, INGREDIENTS)
        .uniqueId(RESULT);

    RecipeKey<Item> UPGRADE_RESULT_CELL = ItemIdComponent.TYPE.instance().outputKey("result_cell");
    RecipeKey<Item> UPGRADE_INPUT_CELL = ItemIdComponent.TYPE.instance().inputKey("input_cell");
    RecipeKey<Item> UPGRADE_INPUT_COMPONENT = ItemIdComponent.TYPE.instance().inputKey("input_component");
    RecipeKey<Item> UPGRADE_RESULT_COMPONENT = ItemIdComponent.TYPE.instance().outputKey("result_component");

    RecipeSchema STORAGE_CELL_UPGRADE = new RecipeSchema(UPGRADE_RESULT_CELL, UPGRADE_INPUT_CELL, UPGRADE_INPUT_COMPONENT, UPGRADE_RESULT_COMPONENT)
        .uniqueId(UPGRADE_RESULT_CELL);

    RecipeKey<List<ItemStack>> DISASSEMBLY_ITEMS = ItemStackComponent.ITEM_STACK.instance().asList().outputKey("cell_disassembly_items");
    RecipeKey<Item> DISASSEMBLY_CELL = ItemIdComponent.TYPE.instance().inputKey("cell");

    RecipeSchema STORAGE_CELL_DISASSEMBLY = new RecipeSchema(DISASSEMBLY_ITEMS, DISASSEMBLY_CELL)
        .uniqueId(DISASSEMBLY_CELL);

    RecipeKey<Block> CRAFTING_UNIT_BLOCK = BlockComponent.BLOCK.instance().outputKey("upgraded_block");
    RecipeKey<Item> CRAFTING_UNIT_ITEM = ItemIdComponent.TYPE.instance().inputKey("upgrade_item");

    RecipeSchema CRAFTING_UNIT_TRANSFORM = new RecipeSchema(CRAFTING_UNIT_BLOCK, CRAFTING_UNIT_ITEM)
        .uniqueId(CRAFTING_UNIT_BLOCK);
}
