package nadiendev.kjsinfinityextras.compat.ftbstuff;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import net.neoforged.neoforge.fluids.FluidStack;

public interface FtbStuffSchemas {
    RecipeKey<String> OUTPUT = StringComponent.STRING.key("output", ComponentRole.OUTPUT);
    RecipeKey<String> INPUT = StringComponent.STRING.key("input", ComponentRole.INPUT);
    RecipeKey<FluidStack> FLUID = FluidStackComponent.FLUID_STACK.key("fluid", ComponentRole.INPUT);
    RecipeKey<Double> CHANCE = NumberComponent.DOUBLE.range(0.0, 1.0).key("chance", ComponentRole.OTHER).optional(1.0).functionNames("chance");
    RecipeKey<Boolean> CONSUME_FLUID_ON_FAIL = BooleanComponent.BOOLEAN.key("consume_fluid_on_fail", ComponentRole.OTHER).optional(false)
        .functionNames("consumeFluidOnFail", "consume_fluid_on_fail");

    RecipeSchema DRIPPER = new RecipeSchema(OUTPUT, INPUT, FLUID, CHANCE, CONSUME_FLUID_ON_FAIL)
        .constructor(OUTPUT, INPUT, FLUID)
        .constructor(OUTPUT, INPUT, FLUID, CHANCE);
}
