package nadiendev.kjsinfinityextras.compat.twilightforest;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BookCategoryComponent;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.postprocessing.KeyPatternCleanupPostProcessor;
import dev.latvian.mods.kubejs.util.TinyMap;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.SafeAddToListFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public interface TwilightForestSchemas {
    RecipeComponent<Ingredient> OPTIONAL_INGREDIENT = IngredientComponent.OPTIONAL_INGREDIENT.instance();

    RecipeKey<List<String>> PATTERN = StringComponent.STRING.instance().asList().otherKey("pattern");
    RecipeKey<CraftingBookCategory> CATEGORY = BookCategoryComponent.CRAFTING_BOOK_CATEGORY.otherKey("category").optional(CraftingBookCategory.MISC).functionNames("category");

    private static RecipeSchema withCategories(RecipeSchema schema) {
        return schema
            .setOpFunction("buildingCategory", CATEGORY, CraftingBookCategory.BUILDING)
            .setOpFunction("redstoneCategory", CATEGORY, CraftingBookCategory.REDSTONE)
            .setOpFunction("equipmentCategory", CATEGORY, CraftingBookCategory.EQUIPMENT);
    }

    RecipeKey<Ingredient> UNCRAFTING_INPUT = IngredientComponent.INGREDIENT.inputKey("input");
    RecipeKey<TinyMap<Character, Ingredient>> UNCRAFTING_KEY = OPTIONAL_INGREDIENT.asPatternKey().outputKey("key");
    RecipeKey<Integer> UNCRAFTING_COST = NumberComponent.INT.min(-1).otherKey("cost").optional(-1).functionNames("cost", "xp");
    RecipeKey<Integer> UNCRAFTING_INPUT_COUNT = NumberComponent.INT.min(1).otherKey("input_count").optional(1).functionNames("inputCount", "count");

    RecipeSchema UNCRAFTING = new RecipeSchema(UNCRAFTING_INPUT, PATTERN, UNCRAFTING_KEY, UNCRAFTING_COST, UNCRAFTING_INPUT_COUNT)
        .constructor(PATTERN, UNCRAFTING_KEY, UNCRAFTING_INPUT)
        .constructor(PATTERN, UNCRAFTING_KEY, UNCRAFTING_INPUT, UNCRAFTING_COST)
        .postProcessor(new KeyPatternCleanupPostProcessor("pattern", "key", OPTIONAL_INGREDIENT))
        .uniqueId(UNCRAFTING_INPUT);

    RecipeKey<ItemStack> RESULT = ItemStackComponent.ITEM_STACK.outputKey("result");
    RecipeKey<Ingredient> INPUT = IngredientComponent.INGREDIENT.inputKey("input");
    RecipeKey<Integer> DRYING_TIME = NumberComponent.INT.min(1).otherKey("filter_time").optional(6000).alwaysWrite().functionNames("dryingTime", "filterTime", "time");

    RecipeSchema DRYING = new RecipeSchema(RESULT, INPUT, DRYING_TIME)
        .constructor(RESULT, INPUT)
        .constructor(RESULT, INPUT, DRYING_TIME)
        .uniqueId(RESULT);

    RecipeKey<Ingredient> SMITHING_BASE = IngredientComponent.INGREDIENT.inputKey("base");
    RecipeKey<Ingredient> SMITHING_ADDITION = IngredientComponent.INGREDIENT.inputKey("addition");
    RecipeKey<JsonObject> SMITHING_DATA = TfComponents.COMPONENT_MAP.otherKey("additional_data").optional(new JsonObject()).functionNames("additionalData");

    RecipeSchema NO_TEMPLATE_SMITHING = TfComponents.PutComponentFunction.add(
        new RecipeSchema(SMITHING_BASE, SMITHING_ADDITION, SMITHING_DATA)
            .constructor(SMITHING_BASE, SMITHING_ADDITION),
        "component", SMITHING_DATA);

    RecipeKey<Item> SCEPTER = TfComponents.ITEM_ID.inputKey("scepter");
    RecipeKey<List<Ingredient>> REPAIR_INGREDIENTS = IngredientComponent.INGREDIENT.instance().asListOrSelf().inputKey("repair_ingredients");
    RecipeKey<Integer> REPAIR_DURABILITY = NumberComponent.INT.min(0).otherKey("durability");

    RecipeSchema SCEPTER_REPAIR = withCategories(SafeAddToListFunction.add(
        new RecipeSchema(SCEPTER, REPAIR_INGREDIENTS, REPAIR_DURABILITY, CATEGORY)
            .constructor(SCEPTER, REPAIR_INGREDIENTS, REPAIR_DURABILITY)
            .uniqueId(SCEPTER),
        "addRepairIngredient", REPAIR_INGREDIENTS));

    RecipeKey<String> MODIFIER = StringComponent.ID.otherKey("modifier_key");

    RecipeKey<TinyMap<Character, Ingredient>> KEY = OPTIONAL_INGREDIENT.asPatternKey().inputKey("key");
    RecipeKey<Boolean> IS_ROTATED = BooleanComponent.BOOLEAN.otherKey("is_rotated").optional(false).alwaysWrite().functionNames("isRotated");

    KubeRecipeFactory NESTED_PATTERN_FACTORY = new KubeRecipeFactory(KubeJSInfinityExtras.id("twilightforest_nested_pattern"), NestedPatternKubeRecipe.class, NestedPatternKubeRecipe::new);

    RecipeSchema TRAVELLERS_MODIFIER_SHAPED = new RecipeSchema(MODIFIER, PATTERN, KEY, IS_ROTATED)
        .factory(NESTED_PATTERN_FACTORY)
        .constructor(MODIFIER, PATTERN, KEY)
        .postProcessor(new KeyPatternCleanupPostProcessor("pattern", "key", OPTIONAL_INGREDIENT))
        .setOpFunction("rotated", IS_ROTATED, true);

    RecipeKey<List<Ingredient>> INGREDIENTS = IngredientComponent.INGREDIENT.instance().asListOrSelf().inputKey("ingredients");

    RecipeSchema TRAVELLERS_MODIFIER_SHAPELESS = SafeAddToListFunction.add(
        new RecipeSchema(MODIFIER, INGREDIENTS)
            .constructor(MODIFIER, INGREDIENTS),
        "addIngredient", INGREDIENTS);

    RecipeSchema SPECIAL = withCategories(new RecipeSchema(CATEGORY).constructor());

    RecipeKey<Ingredient> PORTAL_ACTIVATOR_ITEM = IngredientComponent.INGREDIENT.inputKey("activator");
    RecipeKey<Boolean> PORTAL_KEEP_DEFAULT = BooleanComponent.BOOLEAN.otherKey("keep_default").optional(false).noFunctions();

    KubeRecipeFactory PORTAL_ACTIVATOR_FACTORY = new KubeRecipeFactory(KubeJSInfinityExtras.id("twilightforest_portal_activator"),
        PortalActivators.PortalActivatorKubeRecipe.class, PortalActivators.PortalActivatorKubeRecipe::new);

    RecipeSchema PORTAL_ACTIVATOR = new RecipeSchema(PORTAL_ACTIVATOR_ITEM, PORTAL_KEEP_DEFAULT)
        .factory(PORTAL_ACTIVATOR_FACTORY)
        .typeOverride(ResourceLocation.fromNamespaceAndPath(TwilightForestPlugin.MOD_ID, "uncrafting"))
        .constructor(PORTAL_ACTIVATOR_ITEM)
        .setOpFunction("keepDefault", PORTAL_KEEP_DEFAULT, true);
}
