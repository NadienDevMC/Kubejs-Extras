package nadiendev.kjsinfinityextras.compat.enchanted;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.util.IntBounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Locale;

public interface EnchantedSchemas {
    Codec<Integer> HEX_INT = Codec.STRING.comapFlatMap(s -> {
        try {
            return DataResult.success(Integer.parseUnsignedInt(s, 16));
        } catch (NumberFormatException ex) {
            return DataResult.error(() -> "Not a valid hex colour: " + s);
        }
    }, i -> String.format(Locale.ROOT, "%06X", i & 0xFFFFFF));

    RecipeComponent<ItemStack> STACK = ItemStackComponent.ITEM_STACK.instance();
    RecipeComponent<Integer> HEX_COLOUR = NumberComponent.INT.withCodec(HEX_INT);

    RecipeKey<ItemStack> RESULT = ItemStackComponent.ITEM_STACK.outputKey("result");
    RecipeKey<List<ItemStack>> INGREDIENTS = STACK.asList().inputKey("ingredients");

    RecipeKey<Ingredient> BYPRODUCT_INGREDIENT = IngredientComponent.INGREDIENT.inputKey("ingredient");

    RecipeSchema BYPRODUCT = new RecipeSchema(RESULT, BYPRODUCT_INGREDIENT)
        .constructor(RESULT, BYPRODUCT_INGREDIENT)
        .uniqueId(RESULT);

    RecipeKey<List<ItemStack>> DISTILLING_RESULTS = STACK.asList().withBounds(IntBounds.of(1, 4)).outputKey("results");
    RecipeKey<List<ItemStack>> DISTILLING_INGREDIENTS = STACK.asList().withBounds(IntBounds.of(1, 3)).inputKey("ingredients");
    RecipeKey<Integer> DISTILLING_DURATION = NumberComponent.INT.min(1).otherKey("duration").optional(300).functionNames("duration", "time");
    RecipeKey<Integer> DISTILLING_POWER = NumberComponent.INT.min(0).otherKey("power").optional(750).functionNames("power");

    RecipeSchema DISTILLING = new RecipeSchema(DISTILLING_RESULTS, DISTILLING_INGREDIENTS, DISTILLING_DURATION, DISTILLING_POWER)
        .constructor(DISTILLING_RESULTS, DISTILLING_INGREDIENTS)
        .uniqueId(DISTILLING_RESULTS);

    RecipeKey<Integer> KETTLE_POWER = NumberComponent.INT.min(0).otherKey("power").optional(0).functionNames("power");
    RecipeKey<Boolean> REQUIRES_BOTTLE = BooleanComponent.BOOLEAN.otherKey("requires_bottle").optional(false).functionNames("requiresBottle", "bottle");
    RecipeKey<Integer> COOK_COLOUR = HEX_COLOUR.otherKey("cook_colour").optional(0x2D155E).functionNames("cookColour", "cookColor");
    RecipeKey<Integer> FINAL_COLOUR = HEX_COLOUR.otherKey("final_colour").optional(0x4A1AAD).functionNames("finalColour", "finalColor");

    RecipeSchema KETTLE = new RecipeSchema(RESULT, INGREDIENTS, KETTLE_POWER, REQUIRES_BOTTLE, COOK_COLOUR, FINAL_COLOUR)
        .constructor(RESULT, INGREDIENTS)
        .constructor(RESULT, INGREDIENTS, KETTLE_POWER)
        .uniqueId(RESULT);

    RecipeSchema WITCH_CAULDRON = new RecipeSchema(RESULT, INGREDIENTS, KETTLE_POWER, REQUIRES_BOTTLE, COOK_COLOUR, FINAL_COLOUR)
        .typeOverride(ResourceLocation.fromNamespaceAndPath("enchanted", "kettle"))
        .constructor(RESULT, INGREDIENTS)
        .constructor(RESULT, INGREDIENTS, KETTLE_POWER)
        .uniqueId(RESULT);

    RecipeKey<List<ItemStack>> SPINNING_INGREDIENTS = STACK.asList().withBounds(IntBounds.of(3, 3)).inputKey("ingredients");
    RecipeKey<Integer> SPINNING_POWER = NumberComponent.INT.min(0).otherKey("power").optional(0).functionNames("power");
    RecipeKey<Integer> SPINNING_DURATION = NumberComponent.INT.min(1).otherKey("duration").optional(300).functionNames("duration", "time");

    RecipeSchema WHEEL = new RecipeSchema(RESULT, SPINNING_INGREDIENTS, SPINNING_POWER, SPINNING_DURATION)
        .constructor(RESULT, SPINNING_INGREDIENTS)
        .constructor(RESULT, SPINNING_INGREDIENTS, SPINNING_POWER)
        .uniqueId(RESULT);

    RecipeSchema SPINNING = new RecipeSchema(RESULT, SPINNING_INGREDIENTS, SPINNING_POWER, SPINNING_DURATION)
        .typeOverride(ResourceLocation.fromNamespaceAndPath("enchanted", "wheel"))
        .constructor(RESULT, SPINNING_INGREDIENTS)
        .constructor(RESULT, SPINNING_INGREDIENTS, SPINNING_POWER)
        .uniqueId(RESULT);
}
