package nadiendev.kjsinfinityextras.compat.nuclearcraft.schema;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import igentuman.nc.api.particle.ParticleIngredient;
import igentuman.nc.api.particle.ParticleStack;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.SafeAddToListFunction;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.util.IntBounds;
import igentuman.nc.compat.kubejs.NcRecipeComponents;
import igentuman.nc.recipe.FluidOutput;
import igentuman.nc.recipe.ItemOutput;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

public final class NCSchemas {
    private NCSchemas() {
    }

    public static final RecipeKey<List<SizedIngredient>> ITEM_INPUTS = SizedIngredientComponent.FLAT.instance()
        .asList().withBounds(IntBounds.OPTIONAL)
        .inputKey("item_inputs").optional(List.of())
        .functionNames("item_inputs", "itemInputs", "itemInput", "items");

    public static final RecipeKey<List<SizedFluidIngredient>> FLUID_INPUTS = SizedFluidIngredientComponent.FLAT.instance()
        .asList().withBounds(IntBounds.OPTIONAL)
        .inputKey("fluid_inputs").optional(List.of())
        .functionNames("fluid_inputs", "fluidInputs", "fluidInput", "fluid", "fluids");

    public static final RecipeKey<List<ItemOutput>> ITEM_OUTPUTS = NcRecipeComponents.ITEM_OUTPUT.instance()
        .asList().withBounds(IntBounds.OPTIONAL)
        .outputKey("item_outputs").optional(List.of())
        .functionNames("item_outputs", "itemOutputs", "itemOutput");

    public static final RecipeKey<List<FluidOutput>> FLUID_OUTPUTS = NcRecipeComponents.FLUID_OUTPUT.instance()
        .asList().withBounds(IntBounds.OPTIONAL)
        .outputKey("fluid_outputs").optional(List.of())
        .functionNames("fluid_outputs", "fluidOutputs", "fluidOutput");

    public static final RecipeKey<Integer> PROCESS_TIME = NumberComponent.INT.otherKey("process_time")
        .optional(200).alwaysWrite()
        .functionNames("process_time", "processTime", "time");

    public static final RecipeKey<Integer> ENERGY_PER_TICK = NumberComponent.INT.otherKey("energy_per_tick")
        .optional(50).alwaysWrite()
        .functionNames("energy_per_tick", "energyPerTick", "energy");

    static final RecipeKey<List<ItemOutput>> MIXED_OUTPUTS = NcRecipeComponents.ITEM_OUTPUT.instance()
        .asList().withBounds(IntBounds.OPTIONAL).outputKey("outputs").noFunctions();
    static final RecipeKey<List<SizedIngredient>> MIXED_INPUTS = SizedIngredientComponent.FLAT.instance()
        .asList().withBounds(IntBounds.OPTIONAL).inputKey("inputs").noFunctions();

    public static final RecipeSchema UNIVERSAL_PROCESSOR = withExtraFunctions(new RecipeSchema(
        ITEM_INPUTS, FLUID_INPUTS, ITEM_OUTPUTS, FLUID_OUTPUTS, PROCESS_TIME, ENERGY_PER_TICK
    )
        .constructor(new MixedProcessorConstructor())
        .constructor(new MixedProcessorConstructor(PROCESS_TIME))
        .constructor(new MixedProcessorConstructor(PROCESS_TIME, ENERGY_PER_TICK))
        .constructor(ITEM_INPUTS, FLUID_INPUTS, ITEM_OUTPUTS, FLUID_OUTPUTS, PROCESS_TIME, ENERGY_PER_TICK));

    private static RecipeSchema withExtraFunctions(RecipeSchema schema) {
        SafeAddToListFunction.add(schema, "extraOutput", ITEM_OUTPUTS);
        SafeAddToListFunction.add(schema, "extraFluidOutput", FLUID_OUTPUTS);
        SafeAddToListFunction.add(schema, "extraInput", ITEM_INPUTS);
        SafeAddToListFunction.add(schema, "extraFluid", FLUID_INPUTS);
        return schema;
    }

    private static RecipeKey<SizedFluidIngredient> inputFluid() {
        return SizedFluidIngredientComponent.FLAT.instance().inputKey("input_fluid")
            .functionNames("input_fluid", "inputFluid", "input");
    }

    private static RecipeKey<FluidOutput> outputFluid() {
        return NcRecipeComponents.FLUID_OUTPUT.instance().outputKey("output_fluid")
            .functionNames("output_fluid", "outputFluid", "output");
    }

    private static RecipeKey<Ingredient> itemInput() {
        return IngredientComponent.INGREDIENT.instance().inputKey("input")
            .functionNames("input");
    }

    private static RecipeKey<ItemOutput> itemOutput() {
        return NcRecipeComponents.ITEM_OUTPUT.instance().outputKey("output")
            .functionNames("output");
    }

    public static final RecipeSchema FISSION_REACTOR;

    static {
        RecipeKey<ItemOutput> output = itemOutput();
        RecipeKey<Ingredient> input = itemInput();
        RecipeKey<Integer> time = NumberComponent.INT.otherKey("process_time").optional(4800).alwaysWrite()
            .functionNames("process_time", "processTime", "time");
        RecipeKey<Integer> power = NumberComponent.INT.otherKey("power").optional(240).alwaysWrite()
            .functionNames("power", "energy");
        RecipeKey<Integer> heat = NumberComponent.INT.otherKey("heat").optional(50).alwaysWrite()
            .functionNames("heat");
        FISSION_REACTOR = new RecipeSchema(output, input, time, power, heat)
            .constructor(output, input)
            .constructor(output, input, time)
            .constructor(output, input, time, power)
            .constructor(output, input, time, power, heat);
    }

    public static final RecipeSchema FISSION_BOILING = fluidToFluid(
        NumberComponent.INT.otherKey("heat_required").optional(100).alwaysWrite()
            .functionNames("heat_required", "heatRequired", "heat"));

    public static final RecipeSchema FUSION_COOLANT = fluidToFluid(
        NumberComponent.INT.otherKey("cooling_rate").optional(1000).alwaysWrite()
            .functionNames("cooling_rate", "coolingRate", "cooling", "coolant"));

    public static final RecipeSchema FUSION_REACTOR;

    static {
        RecipeKey<List<FluidOutput>> outputs = NcRecipeComponents.FLUID_OUTPUT.instance().asList()
            .outputKey("outputs").functionNames("outputs");
        RecipeKey<SizedFluidIngredient> inputA = SizedFluidIngredientComponent.FLAT.instance().inputKey("input_a")
            .functionNames("input_a", "inputA");
        RecipeKey<SizedFluidIngredient> inputB = SizedFluidIngredientComponent.FLAT.instance().inputKey("input_b")
            .functionNames("input_b", "inputB");
        RecipeKey<Integer> energy = NumberComponent.INT.otherKey("energy").optional(100000).alwaysWrite()
            .functionNames("energy");
        RecipeKey<Double> temperature = NumberComponent.DOUBLE.otherKey("optimal_temperature").optional(1.0E9).alwaysWrite()
            .functionNames("optimal_temperature", "optimalTemperature", "temperature", "heat");
        RecipeKey<Integer> time = NumberComponent.INT.otherKey("process_time").optional(200).alwaysWrite()
            .functionNames("process_time", "processTime", "time");
        FUSION_REACTOR = new RecipeSchema(outputs, inputA, inputB, energy, temperature, time)
            .constructor(outputs, inputA, inputB)
            .constructor(outputs, inputA, inputB, energy)
            .constructor(outputs, inputA, inputB, energy, temperature)
            .constructor(outputs, inputA, inputB, energy, temperature, time);
    }

    public static final RecipeSchema HEAT_EXCHANGER = fluidToFluid(
        NumberComponent.INT.otherKey("heat").optional(100).alwaysWrite().functionNames("heat"));

    public static final RecipeSchema TURBINE = fluidToFluid(
        NumberComponent.DOUBLE.otherKey("power_modifier").optional(1.0).alwaysWrite()
            .functionNames("power_modifier", "powerModifier", "power", "energy"));

    public static final RecipeSchema NUCLEAR_BLAST;

    static {
        RecipeKey<ItemOutput> output = itemOutput();
        RecipeKey<Ingredient> input = itemInput();
        RecipeKey<Double> chance = NumberComponent.DOUBLE.otherKey("chance").optional(1.0)
            .functionNames("chance");
        NUCLEAR_BLAST = new RecipeSchema(output, input, chance)
            .constructor(output, input)
            .constructor(output, input, chance);
    }

    static final RecipeKey<ParticleIngredient> PARTICLE_INPUT = NcRecipeComponents.PARTICLE_INGREDIENT.instance()
        .inputKey("particle_input").defaultOptional().noFunctions();

    static final RecipeKey<List<ParticleIngredient>> PARTICLE_INPUTS = NcRecipeComponents.PARTICLE_INGREDIENT.instance()
        .asList().withBounds(IntBounds.OPTIONAL)
        .inputKey("particle_inputs").optional(List.of()).alwaysWrite().noFunctions();

    static final RecipeKey<List<ParticleStack>> PARTICLE_OUTPUTS = NcRecipeComponents.PARTICLE_STACK.instance()
        .asList().withBounds(IntBounds.OPTIONAL)
        .outputKey("particle_outputs").optional(List.of()).alwaysWrite().noFunctions();

    static final RecipeKey<Double> CROSS_SECTION = NumberComponent.DOUBLE.otherKey("cross_section")
        .optional(1.0).alwaysWrite()
        .functionNames("cross_section", "crossSection");

    static final RecipeKey<Long> RELEASED_ENERGY = NumberComponent.LONG.otherKey("released_energy_kev")
        .optional(0L)
        .functionNames("released_energy_kev", "releasedEnergyKev", "releasedEnergy");

    static final RecipeKey<Integer> PRIORITY = NumberComponent.INT.otherKey("priority")
        .optional(0)
        .functionNames("priority");

    static final RecipeKey<Boolean> ORDERED_INPUTS = BooleanComponent.BOOLEAN.otherKey("ordered_inputs")
        .optional(false)
        .functionNames("ordered_inputs", "orderedInputs");

    private static KubeRecipeFactory particleFactory(String type, RecipeKey<ParticleIngredient> single,
                                                     RecipeKey<List<ParticleIngredient>> multi) {
        return new KubeRecipeFactory(KubeJSInfinityExtras.id("nuclearcraft_" + type), ParticleKubeRecipe.class,
            () -> new ParticleKubeRecipe(type, single, multi, PARTICLE_OUTPUTS));
    }

    public static final RecipeSchema TARGET_CHAMBER = withExtraFunctions(new RecipeSchema(
        ITEM_INPUTS, FLUID_INPUTS, PARTICLE_INPUT, ITEM_OUTPUTS, FLUID_OUTPUTS, PARTICLE_OUTPUTS,
        CROSS_SECTION, RELEASED_ENERGY, PRIORITY
    )
        .factory(particleFactory("target_chamber", PARTICLE_INPUT, null))
        .constructor()
        .constructor(new MixedProcessorConstructor()));

    public static final RecipeSchema DECAY_CHAMBER = new RecipeSchema(
        PARTICLE_INPUT, PARTICLE_OUTPUTS, CROSS_SECTION, RELEASED_ENERGY, PRIORITY
    )
        .factory(particleFactory("decay_chamber", PARTICLE_INPUT, null))
        .constructor();

    public static final RecipeSchema COLLISION_CHAMBER = new RecipeSchema(
        PARTICLE_INPUTS, PARTICLE_OUTPUTS, CROSS_SECTION, RELEASED_ENERGY, ORDERED_INPUTS, PRIORITY
    )
        .factory(particleFactory("collision_chamber", null, PARTICLE_INPUTS))
        .constructor();

    public static final RecipeSchema ACCELERATOR_COOLANT;

    static {
        RecipeKey<FluidOutput> output = outputFluid();
        RecipeKey<SizedFluidIngredient> input = inputFluid();
        RecipeKey<Long> heat = NumberComponent.LONG.otherKey("heat_per_mb").optional(1000L).alwaysWrite()
            .functionNames("heat_per_mb", "heatPerMb", "heat");
        RecipeKey<Long> minimum = NumberComponent.LONG.otherKey("minimum_temperature_k").defaultOptional()
            .functionNames("minimum_temperature_k", "minimumTemperature", "minTemperature");
        ACCELERATOR_COOLANT = new RecipeSchema(output, input, heat, minimum)
            .constructor(output, input)
            .constructor(output, input, heat)
            .constructor(output, input, heat, minimum);
    }

    public static final RecipeSchema KUGELBLITZ_CHAMBER;

    static {
        RecipeKey<ItemOutput> output = itemOutput();
        RecipeKey<SizedIngredient> input = SizedIngredientComponent.FLAT.instance().inputKey("input")
            .functionNames("input");
        RecipeKey<Double> time = NumberComponent.DOUBLE.otherKey("time_modifier").optional(1.0)
            .functionNames("time_modifier", "timeModifier", "time");
        RecipeKey<Double> power = NumberComponent.DOUBLE.otherKey("power_modifier").optional(1.0)
            .functionNames("power_modifier", "powerModifier", "power");
        KUGELBLITZ_CHAMBER = new RecipeSchema(output, input, time, power)
            .constructor(output, input)
            .constructor(output, input, time)
            .constructor(output, input, time, power);
    }

    private static <T> RecipeSchema fluidToFluid(RecipeKey<T> value) {
        RecipeKey<FluidOutput> output = outputFluid();
        RecipeKey<SizedFluidIngredient> input = inputFluid();
        return new RecipeSchema(output, input, value)
            .constructor(output, input)
            .constructor(output, input, value);
    }
}
