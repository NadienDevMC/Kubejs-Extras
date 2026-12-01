package nadiendev.kjsinfinityextras.compat.apotheosis;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.postprocessing.KeyPatternCleanupPostProcessor;
import dev.latvian.mods.kubejs.util.IntBounds;
import dev.latvian.mods.kubejs.util.TinyMap;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingRecipe.OutputData;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;

public interface ApotheosisSchemas {
    RecipeComponent<Ingredient> INGREDIENT = new ApothIngredientComponent(ApothIngredientComponent.APOTH_INGREDIENT);
    RecipeComponent<SizedIngredient> SIZED = SizedIngredientComponent.FLAT.instance();

    Codec<List<String>> STRING_OR_LIST = Codec.either(Codec.STRING, Codec.STRING.listOf()).xmap(
        either -> either.map(List::of, list -> list),
        list -> list.size() == 1 ? Either.left(list.getFirst()) : Either.right(list)
    );

    RecipeKey<List<OutputData>> SALVAGE_OUTPUTS = SalvageOutputComponent.SALVAGE_OUTPUT.instance().asListOrSelf().withBounds(IntBounds.OPTIONAL).outputKey("outputs")
        .optional(List.of()).alwaysWrite().functionNames("outputs");
    RecipeKey<Ingredient> SALVAGE_INPUT = INGREDIENT.inputKey("input");

    RecipeSchema SALVAGING = new RecipeSchema(SALVAGE_OUTPUTS, SALVAGE_INPUT)
        .factory(new KubeRecipeFactory(KubeJSInfinityExtras.id("apotheosis_salvaging"), SalvagingKubeRecipe.class, SalvagingKubeRecipe::new))
        .constructor(SALVAGE_INPUT)
        .constructor(SALVAGE_OUTPUTS, SALVAGE_INPUT);

    RecipeKey<String> REFORGE_RARITY = StringComponent.ID.otherKey("rarity");
    RecipeKey<Integer> MATERIAL_COST = NumberComponent.intRange(1, 99).otherKey("material_cost").optional(2).alwaysWrite().functionNames("materialCost");
    RecipeKey<Integer> SIGIL_COST = NumberComponent.intRange(0, 99).otherKey("sigil_cost").optional(1).alwaysWrite().functionNames("sigilCost");
    RecipeKey<Integer> LEVEL_COST = NumberComponent.intRange(0, 65536).otherKey("level_cost").optional(10).alwaysWrite().functionNames("levelCost", "xpCost");
    RecipeKey<List<String>> TABLES = StringComponent.STRING.instance().asListOrSelf().withCodec(STRING_OR_LIST).otherKey("tables")
        .optional(List.of("apotheosis:simple_reforging_table", "apotheosis:reforging_table")).alwaysWrite().functionNames("tables");

    RecipeSchema REFORGING = new RecipeSchema(REFORGE_RARITY, MATERIAL_COST, SIGIL_COST, LEVEL_COST, TABLES)
        .constructor(REFORGE_RARITY)
        .constructor(REFORGE_RARITY, MATERIAL_COST, SIGIL_COST, LEVEL_COST)
        .uniqueId(REFORGE_RARITY);

    RecipeKey<String> PURITY = StringComponent.STRING.otherKey("purity");
    RecipeKey<List<SizedIngredient>> LEFT = SIZED.asListOrSelf().inputKey("left");
    RecipeKey<List<SizedIngredient>> RIGHT = SIZED.asListOrSelf().inputKey("right");

    RecipeSchema PURITY_UPGRADE = new RecipeSchema(PURITY, LEFT, RIGHT)
        .constructor(PURITY, LEFT, RIGHT)
        .uniqueId(PURITY);

    RecipeKey<ItemStack> CUT_OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("output");
    RecipeKey<Ingredient> CUT_BASE = INGREDIENT.inputKey("base");
    RecipeKey<List<SizedIngredient>> TOP = SIZED.asListOrSelf().inputKey("top");

    RecipeSchema BASIC_GEM_CUTTING = new RecipeSchema(CUT_OUTPUT, CUT_BASE, TOP, LEFT, RIGHT)
        .constructor(CUT_OUTPUT, CUT_BASE, TOP, LEFT, RIGHT)
        .uniqueId(CUT_OUTPUT);

    RecipeKey<ItemStack> UPGRADE_RESULT = ItemStackComponent.ITEM_STACK.outputKey("result");
    RecipeKey<Ingredient> TEMPLATE = INGREDIENT.inputKey("template");
    RecipeKey<Ingredient> BASE = INGREDIENT.inputKey("base");
    RecipeKey<SizedIngredient> ADDITION = SIZED.inputKey("addition");

    RecipeSchema SIZED_UPGRADE = new RecipeSchema(UPGRADE_RESULT, TEMPLATE, BASE, ADDITION)
        .constructor(UPGRADE_RESULT, TEMPLATE, BASE, ADDITION)
        .uniqueId(UPGRADE_RESULT);

    RecipeKey<Ingredient> SOCKET_INPUT = INGREDIENT.inputKey("input");
    RecipeKey<Integer> MAX_SOCKETS = NumberComponent.intRange(0, 16).otherKey("max_sockets").optional(3).alwaysWrite().functionNames("maxSockets");

    RecipeSchema ADD_SOCKETS = new RecipeSchema(SOCKET_INPUT, MAX_SOCKETS)
        .constructor(SOCKET_INPUT)
        .constructor(SOCKET_INPUT, MAX_SOCKETS)
        .uniqueId(SOCKET_INPUT);

    RecipeKey<List<String>> PATTERN = StringComponent.STRING.instance().asList().otherKey("pattern");
    RecipeKey<TinyMap<Character, Ingredient>> KEY = IngredientComponent.OPTIONAL_INGREDIENT.instance().asPatternKey().inputKey("key");

    RecipeSchema POTION_CHARM_CRAFTING = new RecipeSchema(PATTERN, KEY)
        .constructor(PATTERN, KEY)
        .postProcessor(new KeyPatternCleanupPostProcessor("pattern", "key", IngredientComponent.OPTIONAL_INGREDIENT.instance()));

    RecipeSchema SPECIAL = new RecipeSchema().constructor();
}
