package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.postprocessing.KeyPatternCleanupPostProcessor;
import dev.latvian.mods.kubejs.util.TinyMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;
import java.util.stream.Stream;

public interface ExtendedCraftingSchemas {
    Codec<SizedIngredient> INGREDIENT_WITH_COUNT = RecordCodecBuilder.create(instance -> instance.group(
        Ingredient.Value.MAP_CODEC.forGetter(sized -> sized.ingredient().getValues()[0]),
        Codec.INT.fieldOf("count").forGetter(SizedIngredient::count)
    ).apply(instance, (value, count) -> new SizedIngredient(Ingredient.fromValues(Stream.of(value)), count)));

    RecipeComponent<Ingredient> INGREDIENT = IngredientComponent.INGREDIENT.instance();
    RecipeComponent<Ingredient> OPTIONAL_INGREDIENT = IngredientComponent.OPTIONAL_INGREDIENT.instance();

    RecipeKey<ItemStack> RESULT = ItemStackComponent.ITEM_STACK.outputKey("result");
    RecipeKey<List<String>> PATTERN = StringComponent.STRING.instance().asList().otherKey("pattern");
    RecipeKey<TinyMap<Character, Ingredient>> KEY = OPTIONAL_INGREDIENT.asPatternKey().inputKey("key");
    RecipeKey<List<Ingredient>> INGREDIENTS = INGREDIENT.asList().inputKey("ingredients");

    RecipeKey<Integer> TIER = NumberComponent.intRange(0, 4).otherKey("tier").optional(0).functionNames("tier");

    RecipeSchema SHAPED_TABLE = new RecipeSchema(RESULT, PATTERN, KEY, TIER)
        .constructor(RESULT, PATTERN, KEY)
        .constructor(RESULT, PATTERN, KEY, TIER)
        .postProcessor(new KeyPatternCleanupPostProcessor("pattern", "key", OPTIONAL_INGREDIENT))
        .uniqueId(RESULT);

    RecipeSchema SHAPELESS_TABLE = new RecipeSchema(RESULT, INGREDIENTS, TIER)
        .constructor(RESULT, INGREDIENTS)
        .constructor(RESULT, INGREDIENTS, TIER)
        .uniqueId(RESULT);

    RecipeKey<Ingredient> COMBINATION_INPUT = IngredientComponent.INGREDIENT.inputKey("input");
    RecipeKey<Integer> COMBINATION_POWER_COST = NumberComponent.INT.min(0).otherKey("power_cost").optional(100000).alwaysWrite().functionNames("powerCost", "energy");
    RecipeKey<Integer> COMBINATION_POWER_RATE = NumberComponent.INT.min(0).otherKey("power_rate").optional(500).functionNames("powerRate");

    RecipeSchema COMBINATION = new RecipeSchema(RESULT, COMBINATION_INPUT, INGREDIENTS, COMBINATION_POWER_COST, COMBINATION_POWER_RATE)
        .constructor(RESULT, COMBINATION_INPUT, INGREDIENTS)
        .constructor(RESULT, COMBINATION_INPUT, INGREDIENTS, COMBINATION_POWER_COST)
        .uniqueId(RESULT);

    RecipeKey<SizedIngredient> COMPRESSOR_INGREDIENT = SizedIngredientComponent.SIZED_INGREDIENT.instance().withCodec(INGREDIENT_WITH_COUNT).inputKey("ingredient");
    RecipeKey<Ingredient> COMPRESSOR_CATALYST = IngredientComponent.INGREDIENT.inputKey("catalyst")
        .optional(type -> Ingredient.of(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("extendedcrafting", "ultimate_catalyst"))))
        .alwaysWrite()
        .functionNames("catalyst");
    RecipeKey<Integer> COMPRESSOR_POWER_COST = NumberComponent.INT.min(0).otherKey("power_cost").optional(5000000).alwaysWrite().functionNames("powerCost", "energy");
    RecipeKey<Integer> COMPRESSOR_POWER_RATE = NumberComponent.INT.min(0).otherKey("power_rate").optional(5000).functionNames("powerRate");

    RecipeSchema COMPRESSOR = new RecipeSchema(RESULT, COMPRESSOR_INGREDIENT, COMPRESSOR_CATALYST, COMPRESSOR_POWER_COST, COMPRESSOR_POWER_RATE)
        .constructor(RESULT, COMPRESSOR_INGREDIENT)
        .constructor(RESULT, COMPRESSOR_INGREDIENT, COMPRESSOR_CATALYST)
        .constructor(RESULT, COMPRESSOR_INGREDIENT, COMPRESSOR_CATALYST, COMPRESSOR_POWER_COST)
        .uniqueId(RESULT);

    RecipeKey<Integer> CRAFTING_TIME = NumberComponent.INT.min(1).otherKey("crafting_time").optional(20).functionNames("craftingTime", "time");

    RecipeSchema SHAPED_ENDER_CRAFTER = new RecipeSchema(RESULT, PATTERN, KEY, CRAFTING_TIME)
        .constructor(RESULT, PATTERN, KEY)
        .constructor(RESULT, PATTERN, KEY, CRAFTING_TIME)
        .postProcessor(new KeyPatternCleanupPostProcessor("pattern", "key", OPTIONAL_INGREDIENT))
        .uniqueId(RESULT);

    RecipeSchema SHAPELESS_ENDER_CRAFTER = new RecipeSchema(RESULT, INGREDIENTS, CRAFTING_TIME)
        .constructor(RESULT, INGREDIENTS)
        .constructor(RESULT, INGREDIENTS, CRAFTING_TIME)
        .uniqueId(RESULT);

    RecipeKey<Integer> POWER_REQUIRED = NumberComponent.INT.min(0).otherKey("power_required").optional(100000).alwaysWrite().functionNames("powerRequired", "power", "energy");
    RecipeKey<Integer> FLUX_POWER_RATE = NumberComponent.INT.min(0).otherKey("power_rate").optional(1000).functionNames("powerRate");

    RecipeSchema SHAPED_FLUX_CRAFTER = new RecipeSchema(RESULT, PATTERN, KEY, POWER_REQUIRED, FLUX_POWER_RATE)
        .constructor(RESULT, PATTERN, KEY)
        .constructor(RESULT, PATTERN, KEY, POWER_REQUIRED)
        .postProcessor(new KeyPatternCleanupPostProcessor("pattern", "key", OPTIONAL_INGREDIENT))
        .uniqueId(RESULT);

    RecipeSchema SHAPELESS_FLUX_CRAFTER = new RecipeSchema(RESULT, INGREDIENTS, POWER_REQUIRED, FLUX_POWER_RATE)
        .constructor(RESULT, INGREDIENTS)
        .constructor(RESULT, INGREDIENTS, POWER_REQUIRED)
        .uniqueId(RESULT);
}
