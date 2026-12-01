package nadiendev.kjsinfinityextras.compat.excessiveutilities;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.postprocessing.KeyPatternCleanupPostProcessor;
import dev.latvian.mods.kubejs.util.IntBounds;
import dev.latvian.mods.kubejs.util.TinyMap;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

public interface ExcessiveUtilitiesSchemas {
    RecipeComponent<Ingredient> OPTIONAL_INGREDIENT = IngredientComponent.OPTIONAL_INGREDIENT.instance();

    RecipeKey<ItemStack> CRUSHER_PRIMARY = ItemStackComponent.ITEM_STACK.outputKey("primary_output");
    RecipeKey<Ingredient> INGREDIENT = IngredientComponent.INGREDIENT.inputKey("ingredient");
    RecipeKey<ItemStack> CRUSHER_SECONDARY = ItemStackComponent.ITEM_STACK.outputKey("secondary_output").defaultOptional().functionNames("secondaryOutput");
    RecipeKey<Float> CRUSHER_SECONDARY_CHANCE = NumberComponent.floatRange(0F, 1F).otherKey("secondary_chance").optional(0F).functionNames("secondaryChance", "chance");
    RecipeKey<Integer> CRUSHER_TICKS = NumberComponent.INT.min(1).otherKey("ticks").optional(200).functionNames("ticks", "time");
    RecipeKey<Integer> CRUSHER_FE_PER_TICK = NumberComponent.INT.min(0).otherKey("fe_per_tick").optional(20).functionNames("fePerTick", "energy");

    RecipeSchema CRUSHER = new RecipeSchema(CRUSHER_PRIMARY, INGREDIENT, CRUSHER_SECONDARY, CRUSHER_SECONDARY_CHANCE, CRUSHER_TICKS, CRUSHER_FE_PER_TICK)
        .constructor(CRUSHER_PRIMARY, INGREDIENT)
        .constructor(CRUSHER_PRIMARY, INGREDIENT, CRUSHER_SECONDARY, CRUSHER_SECONDARY_CHANCE)
        .uniqueId(CRUSHER_PRIMARY);

    RecipeKey<ItemStack> OUTPUT = ItemStackComponent.ITEM_STACK.outputKey("output");
    RecipeKey<SizedIngredient> ENCHANTER_LEFT = SizedIngredientComponent.SIZED_INGREDIENT.inputKey("left");
    RecipeKey<SizedIngredient> ENCHANTER_RIGHT = SizedIngredientComponent.SIZED_INGREDIENT.inputKey("right");
    RecipeKey<Integer> ENCHANTER_FE_PER_TICK = NumberComponent.INT.min(0).otherKey("fe_per_tick").optional(40).alwaysWrite().functionNames("fePerTick", "energy");
    RecipeKey<Integer> ENCHANTER_TICKS = NumberComponent.INT.min(1).otherKey("ticks").optional(600).alwaysWrite().functionNames("ticks", "time");
    RecipeKey<Float> ENCHANTER_POWER = NumberComponent.FLOAT.min(0F).otherKey("enchanting_power").optional(15F).functionNames("enchantingPower");

    RecipeSchema ENCHANTER = new RecipeSchema(OUTPUT, ENCHANTER_LEFT, ENCHANTER_RIGHT, ENCHANTER_FE_PER_TICK, ENCHANTER_TICKS, ENCHANTER_POWER)
        .constructor(OUTPUT, ENCHANTER_LEFT, ENCHANTER_RIGHT)
        .constructor(OUTPUT, ENCHANTER_LEFT, ENCHANTER_RIGHT, ENCHANTER_FE_PER_TICK, ENCHANTER_TICKS)
        .uniqueId(OUTPUT);

    RecipeKey<Double> RESONATOR_GP_COST = NumberComponent.DOUBLE.min(0D).otherKey("gp_cost").optional(1D).alwaysWrite().functionNames("gpCost", "gp");

    RecipeSchema RESONATOR = new RecipeSchema(OUTPUT, INGREDIENT, RESONATOR_GP_COST)
        .constructor(OUTPUT, INGREDIENT, RESONATOR_GP_COST)
        .constructor(OUTPUT, INGREDIENT)
        .uniqueId(OUTPUT);

    RecipeKey<String> WI_ON = EuComponents.BLOCK_OR_TAG.otherKey("on").defaultOptional().functionNames("on");
    RecipeKey<List<String>> WI_ADJACENT = EuComponents.BLOCK_OR_TAG.instance().asList().withBounds(IntBounds.OPTIONAL).otherKey("adjacent").optional(List.of()).functionNames("adjacent");
    RecipeKey<String> WI_BEHIND = EuComponents.BLOCK_OR_TAG.otherKey("behind").defaultOptional().functionNames("behind");
    RecipeKey<FluidStack> FLUID_OUTPUT = FluidStackComponent.FLUID_STACK.outputKey("output");

    RecipeSchema WORLD_INTERACTION_ITEM = new RecipeSchema(OUTPUT, WI_ON, WI_ADJACENT, WI_BEHIND)
        .constructor(OUTPUT)
        .constructor(OUTPUT, WI_ON)
        .constructor(OUTPUT, WI_ON, WI_ADJACENT)
        .uniqueId(OUTPUT);

    RecipeSchema WORLD_INTERACTION_FLUID = new RecipeSchema(FLUID_OUTPUT, WI_ON, WI_ADJACENT, WI_BEHIND)
        .constructor(FLUID_OUTPUT)
        .constructor(FLUID_OUTPUT, WI_ON)
        .constructor(FLUID_OUTPUT, WI_ON, WI_ADJACENT)
        .uniqueId(FLUID_OUTPUT);

    RecipeKey<Integer> FE_PER_TICK = NumberComponent.INT.min(1).otherKey("fe_per_tick").optional(40).alwaysWrite().functionNames("fePerTick", "energy");
    RecipeKey<Integer> DURATION = NumberComponent.INT.min(1).otherKey("duration").optional(400).alwaysWrite().functionNames("duration", "ticks", "time");

    RecipeKey<String> SINGLE_ITEM_GENERATOR = EuComponents.SINGLE_ITEM_GENERATOR.otherKey("generator_type");

    RecipeSchema SINGLE_ITEM_FUEL = new RecipeSchema(SINGLE_ITEM_GENERATOR, INGREDIENT, FE_PER_TICK, DURATION)
        .constructor(SINGLE_ITEM_GENERATOR, INGREDIENT)
        .constructor(SINGLE_ITEM_GENERATOR, INGREDIENT, FE_PER_TICK, DURATION);

    RecipeKey<String> ITEM_AND_FLUID_GENERATOR = EuComponents.ITEM_AND_FLUID_GENERATOR.otherKey("generator_type");
    RecipeKey<Ingredient> ITEM_INGREDIENT = IngredientComponent.INGREDIENT.inputKey("item_ingredient");
    RecipeKey<SizedFluidIngredient> FLUID_INGREDIENT = SizedFluidIngredientComponent.FLAT.inputKey("fluid_ingredient");

    RecipeSchema ITEM_AND_FLUID_FUEL = new RecipeSchema(ITEM_AND_FLUID_GENERATOR, ITEM_INGREDIENT, FLUID_INGREDIENT, FE_PER_TICK, DURATION)
        .constructor(ITEM_AND_FLUID_GENERATOR, ITEM_INGREDIENT, FLUID_INGREDIENT)
        .constructor(ITEM_AND_FLUID_GENERATOR, ITEM_INGREDIENT, FLUID_INGREDIENT, FE_PER_TICK, DURATION);

    RecipeKey<SizedFluidIngredient> MAGMATIC_INGREDIENT = SizedFluidIngredientComponent.FLAT.inputKey("ingredient");

    RecipeSchema MAGMATIC_FUEL = new RecipeSchema(MAGMATIC_INGREDIENT, FE_PER_TICK, DURATION)
        .constructor(MAGMATIC_INGREDIENT)
        .constructor(MAGMATIC_INGREDIENT, FE_PER_TICK, DURATION);

    RecipeKey<ItemStack> RESULT = ItemStackComponent.ITEM_STACK.outputKey("result");
    RecipeKey<List<String>> PATTERN = StringComponent.STRING.instance().asList().otherKey("pattern");
    RecipeKey<TinyMap<Character, Ingredient>> KEY = OPTIONAL_INGREDIENT.asPatternKey().inputKey("key");

    KubeRecipeFactory NESTED_PATTERN_FACTORY = new KubeRecipeFactory(KubeJSInfinityExtras.id("excessive_utilities_nested_pattern"), NestedPatternKubeRecipe.class, NestedPatternKubeRecipe::new);

    private static RecipeSchema shaped(RecipeKey<?>... extra) {
        RecipeKey<?>[] keys = new RecipeKey<?>[3 + extra.length];
        keys[0] = RESULT;
        keys[1] = PATTERN;
        keys[2] = KEY;
        System.arraycopy(extra, 0, keys, 3, extra.length);

        RecipeSchema schema = new RecipeSchema(keys)
            .factory(NESTED_PATTERN_FACTORY)
            .constructor(RESULT, PATTERN, KEY);

        if (extra.length > 0) {
            schema.constructor(keys);
        }

        return schema
            .postProcessor(new KeyPatternCleanupPostProcessor("pattern", "key", OPTIONAL_INGREDIENT))
            .uniqueId(RESULT);
    }

    RecipeKey<Integer> QED_CRYSTAL_TICKS = NumberComponent.INT.min(1).otherKey("crystal_ticks").optional(300).alwaysWrite().functionNames("crystalTicks", "ticks", "time");
    RecipeSchema QED = shaped(QED_CRYSTAL_TICKS);

    RecipeKey<String> STABILITY = EuComponents.STABILITY.otherKey("stability").optional("either").functionNames("stability");
    RecipeSchema SHAPED_UNSTABLE = shaped(STABILITY);

    RecipeKey<String> INVERSION = EuComponents.INVERSION.otherKey("inversion").optional("either").functionNames("inversion");
    RecipeSchema SHAPED_DIVISION = shaped(INVERSION);

    RecipeSchema SHAPED_SPECIAL = shaped();
}
