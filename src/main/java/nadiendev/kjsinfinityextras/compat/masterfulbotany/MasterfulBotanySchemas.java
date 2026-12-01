package nadiendev.kjsinfinityextras.compat.masterfulbotany;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.util.IntBounds;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import velrondevs.masterfulbotany.common.crafting.RuneRitualRecipe.RunePosition;

import java.util.List;

public interface MasterfulBotanySchemas {
    RecipeKey<ItemStack> INFUSER_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("output");
    RecipeKey<List<Ingredient>> INFUSER_INGREDIENTS = IngredientComponent.INGREDIENT.instance().asList().inputKey("ingredients");
    RecipeKey<Integer> INFUSER_MANA = NumberComponent.INT.min(0).otherKey("mana").optional(500000).alwaysWrite().functionNames("mana");
    RecipeKey<Integer> FROM_COLOR = NumberComponent.INT.otherKey("fromColor").optional(0x0000FF).alwaysWrite().functionNames("fromColor", "fromColour");
    RecipeKey<Integer> TO_COLOR = NumberComponent.INT.otherKey("toColor").optional(0x00FF00).alwaysWrite().functionNames("toColor", "toColour");

    RecipeSchema INFUSER = new RecipeSchema(INFUSER_OUTPUT, INFUSER_INGREDIENTS, INFUSER_MANA, FROM_COLOR, TO_COLOR)
        .constructor(INFUSER_OUTPUT, INFUSER_INGREDIENTS)
        .constructor(INFUSER_OUTPUT, INFUSER_INGREDIENTS, INFUSER_MANA)
        .uniqueId(INFUSER_OUTPUT);

    RecipeKey<List<ItemStack>> OUTPUTS = ItemStackComponent.ITEM_STACK.instance().asListOrSelf().withBounds(IntBounds.OPTIONAL).outputKey("outputs").optional(List.of()).alwaysWrite();
    RecipeKey<Ingredient> CENTER = IngredientComponent.INGREDIENT.inputKey("center");
    RecipeKey<List<Ingredient>> INPUTS = IngredientComponent.INGREDIENT.instance().asListOrSelf().withBounds(IntBounds.OPTIONAL).inputKey("inputs").optional(List.of()).alwaysWrite().functionNames("inputs");
    RecipeKey<List<RunePosition>> RUNES = RunePositionComponent.RUNE_POSITION.instance().asList().withBounds(IntBounds.OPTIONAL).inputKey("runes").optional(List.of()).alwaysWrite().functionNames("runes");
    RecipeKey<Integer> RITUAL_MANA = NumberComponent.INT.min(0).otherKey("mana").optional(0).functionNames("mana");
    RecipeKey<Integer> TICKS = NumberComponent.INT.min(1).otherKey("ticks").optional(200).functionNames("ticks", "time");
    RecipeKey<String> SPECIAL_INPUT = StringComponent.ID.otherKey("special_input").defaultOptional().functionNames("specialInput");
    RecipeKey<String> SPECIAL_OUTPUT = StringComponent.ID.otherKey("special_output").defaultOptional().functionNames("specialOutput");

    RecipeSchema RUNE_RITUAL = new RecipeSchema(OUTPUTS, CENTER, INPUTS, RUNES, RITUAL_MANA, TICKS, SPECIAL_INPUT, SPECIAL_OUTPUT)
        .factory(new KubeRecipeFactory(KubeJSInfinityExtras.id("masterfulbotany_rune_ritual"), RuneRitualKubeRecipe.class, RuneRitualKubeRecipe::new))
        .constructor(OUTPUTS, CENTER, INPUTS)
        .constructor(OUTPUTS, CENTER, INPUTS, RUNES)
        .constructor(OUTPUTS, CENTER, INPUTS, RUNES, RITUAL_MANA)
        .uniqueId(OUTPUTS);
}
