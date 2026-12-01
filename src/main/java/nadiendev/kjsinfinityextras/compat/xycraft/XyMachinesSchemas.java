package nadiendev.kjsinfinityextras.compat.xycraft;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.BlockStateComponent;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.IgnoreComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.TagKeyComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.function.RecipeFunctionInstance;
import dev.latvian.mods.kubejs.recipe.schema.function.ResolvedRecipeSchemaFunction;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.util.IntBounds;
import dev.latvian.mods.rhino.Wrapper;
import nadiendev.kjsinfinityextras.compat.SafeAddToListFunction;
import nadiendev.kjsinfinityextras.compat.xycraft.XyComponents.ChanceOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

public interface XyMachinesSchemas {
    String MOD_ID = "xycraft_machines";

    static RecipeKey<Long> ticks(long def) {
        return NumberComponent.POSITIVE_LONG.instance().otherKey("ticks").optional(def).alwaysWrite().functionNames("ticks", "time", "duration");
    }

    RecipeKey<Long> TICKS_100 = ticks(100L);
    RecipeKey<Long> TICKS_30 = ticks(30L);

    RecipeKey<Either<FluidStack, ItemStack>> OUTPUT = XyComponents.CONTENT.outputKey("output");
    RecipeKey<Either<FluidStack, ItemStack>> OUTPUT_A = XyComponents.CONTENT.outputKey("output_a");
    RecipeKey<Either<FluidStack, ItemStack>> OUTPUT_B = XyComponents.CONTENT.outputKey("output_b").defaultOptional().functionNames("outputB", "secondOutput");

    RecipeKey<Either<SizedFluidIngredient, SizedIngredient>> CONTENT_INGREDIENT = XyComponents.CONTENT_INGREDIENT.inputKey("ingredient");
    RecipeKey<Either<SizedFluidIngredient, SizedIngredient>> INGREDIENT_A = XyComponents.CONTENT_INGREDIENT.inputKey("ingredient_a");
    RecipeKey<Either<SizedFluidIngredient, SizedIngredient>> INGREDIENT_B = XyComponents.CONTENT_INGREDIENT.inputKey("ingredient_b").defaultOptional().functionNames("ingredientB", "inputB", "secondInput");

    RecipeKey<SizedIngredient> ITEM_INGREDIENT = SizedIngredientComponent.FLAT.inputKey("ingredient");
    RecipeKey<ItemStack> ITEM_RESULT = ItemStackComponent.ITEM_STACK.outputKey("result");

    RecipeKey<Integer> ENTROPY = NumberComponent.INT.otherKey("entropy").optional(0).alwaysWrite().functionNames("entropy");

    static RecipeFunctionInstance function(String name, int arguments, BiConsumer<RecipeScriptContext, List<Object>> body) {
        List<RecipeComponent<?>> args = Collections.nCopies(arguments, IgnoreComponent.INSTANCE);

        return new RecipeFunctionInstance(name, args, new ResolvedRecipeSchemaFunction() {
            @Override
            public List<RecipeComponent<?>> arguments() {
                return args;
            }

            @Override
            public void execute(RecipeScriptContext cx, List<Object> values) {
                try {
                    body.accept(cx, values);
                } catch (Exception ex) {
                    ConsoleJS.SERVER.error("." + name + values + " failed on " + cx.recipe().type.id + " recipe: " + ex.getMessage());
                }
            }
        });
    }

    static Object arg(List<Object> args, int index) {
        Object o = index < args.size() ? args.get(index) : null;

        while (o instanceof Wrapper w) {
            o = w.unwrap();
        }

        return o;
    }

    static <T> void append(KubeRecipe recipe, RecipeKey<List<T>> key, T value) {
        List<T> current = recipe.getValue(key);
        List<T> list = current == null ? new ArrayList<>() : new ArrayList<>(current);
        list.add(value);
        recipe.setValue(key, list);
    }

    RecipeKey<BlockState> SOLIDIFIER_RESULT = BlockStateComponent.BLOCK.outputKey("result");
    RecipeKey<JsonObject> SOLIDIFIER_RULE = XyComponents.RULE.inputKey("rule");

    RecipeSchema SOLIDIFIER = new RecipeSchema(SOLIDIFIER_RESULT, SOLIDIFIER_RULE)
        .constructor(SOLIDIFIER_RESULT, SOLIDIFIER_RULE)
        .uniqueId(SOLIDIFIER_RESULT);

    RecipeKey<List<ChanceOutput>> CRUSHER_RESULTS = XyComponents.CHANCE_OUTPUT.instance().asList().outputKey("results").noFunctions();
    int CRUSHER_MAX_RESULTS = 9;

    static RecipeSchema crusher() {
        RecipeSchema schema = new RecipeSchema(CRUSHER_RESULTS, ITEM_INGREDIENT, TICKS_100)
            .constructor(CRUSHER_RESULTS, ITEM_INGREDIENT)
            .uniqueId(CRUSHER_RESULTS);

        schema.function(function("output", 2, (cx, args) -> {
            ItemStack stack = ItemStackComponent.ITEM_STACK.instance().wrap(cx, arg(args, 0));
            Number chance = arg(args, 1) instanceof Number n ? n : 100;
            List<ChanceOutput> current = cx.recipe().getValue(CRUSHER_RESULTS);

            if (current != null && current.size() >= CRUSHER_MAX_RESULTS) {
                ConsoleJS.SERVER.error("xycraft_machines:crusher recipes can have at most " + CRUSHER_MAX_RESULTS + " results, ignoring " + stack);
                return;
            }

            append(cx.recipe(), CRUSHER_RESULTS, ChanceOutput.of(stack, chance));
        }));

        return schema;
    }

    RecipeSchema CRUSHER = crusher();

    RecipeSchema SQUASHER = new RecipeSchema(ITEM_RESULT, ITEM_INGREDIENT, TICKS_100)
        .constructor(ITEM_RESULT, ITEM_INGREDIENT)
        .uniqueId(ITEM_RESULT);

    RecipeSchema REFINERY = new RecipeSchema(INGREDIENT_A, OUTPUT_A, INGREDIENT_B, OUTPUT_B, TICKS_100)
        .constructor(OUTPUT_A, INGREDIENT_A)
        .constructor(OUTPUT_A, INGREDIENT_A, INGREDIENT_B)
        .uniqueId(OUTPUT_A);

    RecipeKey<Either<SizedFluidIngredient, SizedIngredient>> CENTRIFUGE_INPUT = XyComponents.CONTENT_INGREDIENT.inputKey("input");

    RecipeSchema CENTRIFUGE = new RecipeSchema(CENTRIFUGE_INPUT, OUTPUT_A, OUTPUT_B, TICKS_100)
        .constructor(OUTPUT_A, CENTRIFUGE_INPUT)
        .constructor(OUTPUT_A, OUTPUT_B, CENTRIFUGE_INPUT)
        .uniqueId(OUTPUT_A);

    RecipeSchema BLENDER = new RecipeSchema(INGREDIENT_A, OUTPUT, INGREDIENT_B, TICKS_100)
        .constructor(OUTPUT, INGREDIENT_A)
        .constructor(OUTPUT, INGREDIENT_A, INGREDIENT_B)
        .uniqueId(OUTPUT);

    RecipeSchema ENTROPY_MACHINE = new RecipeSchema(CONTENT_INGREDIENT, OUTPUT, ENTROPY, TICKS_100)
        .constructor(OUTPUT, CONTENT_INGREDIENT)
        .uniqueId(OUTPUT);

    RecipeKey<JsonObject> NODE_RULE = XyComponents.RULE.inputKey("node_rule");

    RecipeSchema ORE_TAP = new RecipeSchema(NODE_RULE, OUTPUT, TICKS_100)
        .constructor(OUTPUT, NODE_RULE)
        .uniqueId(OUTPUT);

    RecipeKey<TagKey<Biome>> VALID_BIOMES = TagKeyComponent.BIOME.otherKey("valid_biomes").functionNames("biomes", "validBiomes");

    RecipeSchema ATMOSPHERIC_VACUUM = new RecipeSchema(VALID_BIOMES, OUTPUT, TICKS_100)
        .constructor(OUTPUT, VALID_BIOMES)
        .uniqueId(OUTPUT);

    RecipeKey<List<Either<SizedFluidIngredient, SizedIngredient>>> BUILDING_INGREDIENTS = XyComponents.CONTENT_INGREDIENT.instance().asList()
        .inputKey("ingredient").noFunctions();

    static RecipeSchema buildings() {
        RecipeSchema schema = new RecipeSchema(BUILDING_INGREDIENTS).constructor(BUILDING_INGREDIENTS);

        return SafeAddToListFunction.add(schema, "ingredient", BUILDING_INGREDIENTS);
    }

    RecipeSchema BUILDINGS = buildings();

    RecipeKey<SizedIngredient> FILL_ITEM = SizedIngredientComponent.FLAT.inputKey("item");
    RecipeKey<SizedFluidIngredient> FILL_FLUID = SizedFluidIngredientComponent.FLAT.inputKey("fluid");

    RecipeSchema FLUID_TANK_FILL = new RecipeSchema(ITEM_RESULT, FILL_ITEM, FILL_FLUID)
        .constructor(ITEM_RESULT, FILL_ITEM, FILL_FLUID)
        .uniqueId(ITEM_RESULT);

    RecipeKey<ItemStack> DRAIN_ITEM_RESULT = ItemStackComponent.ITEM_STACK.inputKey("item_result");
    RecipeKey<FluidStack> DRAIN_FLUID_RESULT = FluidStackComponent.FLUID_STACK.outputKey("fluid_result");
    RecipeKey<SizedIngredient> DRAIN_CONTAINER = SizedIngredientComponent.FLAT.outputKey("container");

    RecipeSchema FLUID_TANK_DRAIN = new RecipeSchema(DRAIN_ITEM_RESULT, DRAIN_FLUID_RESULT, DRAIN_CONTAINER)
        .constructor(DRAIN_CONTAINER, DRAIN_FLUID_RESULT, DRAIN_ITEM_RESULT)
        .uniqueId(DRAIN_FLUID_RESULT);

    RecipeKey<Long> ISOLATOR_OUTPUT = NumberComponent.POSITIVE_LONG.instance().otherKey("output").functionNames("xynergy", "energy");
    RecipeKey<JsonObject> TARGET = XyComponents.RULE.inputKey("target");

    RecipeSchema ISOLATOR = new RecipeSchema(ISOLATOR_OUTPUT, TARGET)
        .constructor(ISOLATOR_OUTPUT, TARGET)
        .uniqueId(TARGET);

    RecipeKey<List<String>> VALID_DIRECTIONS = XyComponents.DIRECTION.instance().asList().withBounds(IntBounds.OPTIONAL)
        .otherKey("valid_directions").optional(List.of()).functionNames("validDirections", "directions");
    RecipeKey<List<JsonObject>> ADJACENT = XyComponents.RULE.instance().asList().withBounds(IntBounds.OPTIONAL)
        .inputKey("adjacent").optional(List.of()).noFunctions();
    RecipeKey<JsonObject> CATALYST = XyComponents.RULE.inputKey("catalyst").defaultOptional().functionNames("catalyst");
    RecipeKey<String> WATERLOGGED_FLUID = XyComponents.FLUID_TYPE_ID.otherKey("waterlogged_fluid").defaultOptional().functionNames("waterloggedFluid", "waterlogged");
    RecipeKey<Boolean> HIDDEN = BooleanComponent.BOOLEAN.otherKey("hidden").optional(false).noFunctions();

    static RecipeSchema extractor() {
        RecipeSchema schema = new RecipeSchema(OUTPUT, TARGET, VALID_DIRECTIONS, ADJACENT, CATALYST, WATERLOGGED_FLUID, TICKS_30, HIDDEN)
            .constructor(OUTPUT, TARGET)
            .uniqueId(OUTPUT);

        SafeAddToListFunction.add(schema, "adjacent", ADJACENT);

        SafeAddToListFunction.add(schema, "validDirection", VALID_DIRECTIONS);

        schema.function(function("adjacentFluid", 1, (cx, args) -> {
            JsonObject rule = XyComponents.fluidRuleOf(cx, arg(args, 0));
            XyComponents.validateRule(rule, arg(args, 0));
            append(cx.recipe(), ADJACENT, rule);
        }));

        schema.function(function("catalystFluid", 1, (cx, args) -> {
            JsonObject rule = XyComponents.fluidRuleOf(cx, arg(args, 0));
            XyComponents.validateRule(rule, arg(args, 0));
            cx.recipe().setValue(CATALYST, rule);
        }));

        schema.function(function("adjacentProperty", 2, (cx, args) ->
            append(cx.recipe(), ADJACENT, XyComponents.propertyRule(String.valueOf(arg(args, 0)), String.valueOf(arg(args, 1))))));
        schema.function(function("catalystProperty", 2, (cx, args) ->
            cx.recipe().setValue(CATALYST, XyComponents.propertyRule(String.valueOf(arg(args, 0)), String.valueOf(arg(args, 1))))));

        schema.function(function("targetState", 1, (cx, args) ->
            cx.recipe().setValue(TARGET, XyComponents.stateRule(cx, String.valueOf(arg(args, 0))))));
        schema.function(function("adjacentState", 1, (cx, args) ->
            append(cx.recipe(), ADJACENT, XyComponents.stateRule(cx, String.valueOf(arg(args, 0))))));
        schema.function(function("catalystState", 1, (cx, args) ->
            cx.recipe().setValue(CATALYST, XyComponents.stateRule(cx, String.valueOf(arg(args, 0))))));

        schema.function(function("hidden", 1, (cx, args) -> {
            Object value = arg(args, 0);
            cx.recipe().setValue(HIDDEN, value == null || (value instanceof Boolean b ? b : Boolean.parseBoolean(String.valueOf(value))));
        }));

        return schema;
    }

    RecipeSchema EXTRACTOR = extractor();

    static void register(RecipeNamespace ns) {
        ns.register("extractor", EXTRACTOR);
        ns.register("isolator", ISOLATOR);
    }
}
