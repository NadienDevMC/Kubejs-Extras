package nadiendev.kjsinfinityextras.compat.justdirethings;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BlockStateComponent;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public interface JustDireThingsSchemas {
    KubeRecipeFactory ID_FACTORY = new KubeRecipeFactory(KubeJSInfinityExtras.id("justdirethings_block_recipe"), RecipeIdKubeRecipe.class, RecipeIdKubeRecipe::new);

    RecipeKey<BlockState> GOO_OUTPUT = BlockStateComponent.BLOCK.key("output", ComponentRole.OUTPUT);
    RecipeKey<BlockState> GOO_INPUT = BlockStateComponent.BLOCK.key("input", ComponentRole.INPUT);
    RecipeKey<TagKey<Block>> GOO_TAG_INPUT = BlockTagInputComponent.TYPE.key("input", ComponentRole.INPUT);
    RecipeKey<Integer> TIER = NumberComponent.intRange(1, 4).key("tierRequirement", ComponentRole.OTHER).optional(1).alwaysWrite().functionNames("tier", "tierRequirement");
    RecipeKey<Integer> DURATION = NumberComponent.INT.min(1).key("craftingDuration", ComponentRole.OTHER).optional(2400).alwaysWrite().functionNames("duration", "time", "craftingDuration");

    RecipeSchema GOOSPREAD = new RecipeSchema(GOO_OUTPUT, GOO_INPUT, TIER, DURATION)
        .factory(ID_FACTORY)
        .constructor(GOO_OUTPUT, GOO_INPUT)
        .uniqueId(GOO_OUTPUT);

    RecipeSchema GOOSPREAD_TAG = new RecipeSchema(GOO_OUTPUT, GOO_TAG_INPUT, TIER, DURATION)
        .factory(ID_FACTORY)
        .constructor(GOO_OUTPUT, GOO_TAG_INPUT)
        .uniqueId(GOO_OUTPUT);

    RecipeKey<BlockState> DROP_OUTPUT = BlockStateComponent.BLOCK.key("output", ComponentRole.OUTPUT);
    RecipeKey<BlockState> DROP_INPUT = BlockStateComponent.BLOCK.key("input", ComponentRole.INPUT);
    RecipeKey<Item> DROP_CATALYST = ItemIdComponent.TYPE.key("catalyst", ComponentRole.INPUT);

    RecipeSchema FLUIDDROP = new RecipeSchema(DROP_OUTPUT, DROP_INPUT, DROP_CATALYST)
        .factory(ID_FACTORY)
        .constructor(DROP_OUTPUT, DROP_INPUT, DROP_CATALYST)
        .uniqueId(DROP_OUTPUT);

    RecipeKey<Ingredient> ABILITY_BASE = IngredientComponent.INGREDIENT.key("base", ComponentRole.INPUT);
    RecipeKey<Ingredient> ABILITY_ADDITION = IngredientComponent.INGREDIENT.key("addition", ComponentRole.INPUT);
    RecipeKey<Ingredient> ABILITY_TEMPLATE = IngredientComponent.OPTIONAL_INGREDIENT.key("template", ComponentRole.INPUT).optional(Ingredient.EMPTY).alwaysWrite().functionNames("template");

    RecipeSchema ABILITY = new RecipeSchema(ABILITY_BASE, ABILITY_ADDITION, ABILITY_TEMPLATE)
        .constructor(ABILITY_BASE, ABILITY_ADDITION)
        .uniqueIds(List.of(ABILITY_BASE, ABILITY_ADDITION));

    RecipeKey<ItemStack> PAXEL_RESULT = ItemStackComponent.ITEM_STACK.key("result", ComponentRole.OUTPUT);
    RecipeKey<Ingredient> PAXEL_TEMPLATE = IngredientComponent.INGREDIENT.key("template", ComponentRole.INPUT);
    RecipeKey<Ingredient> PAXEL_BASE = IngredientComponent.INGREDIENT.key("base", ComponentRole.INPUT);
    RecipeKey<Ingredient> PAXEL_ADDITION = IngredientComponent.INGREDIENT.key("addition", ComponentRole.INPUT);

    RecipeSchema PAXEL = new RecipeSchema(PAXEL_RESULT, PAXEL_TEMPLATE, PAXEL_BASE, PAXEL_ADDITION)
        .constructor(PAXEL_RESULT, PAXEL_TEMPLATE, PAXEL_BASE, PAXEL_ADDITION)
        .uniqueId(PAXEL_RESULT);
}
