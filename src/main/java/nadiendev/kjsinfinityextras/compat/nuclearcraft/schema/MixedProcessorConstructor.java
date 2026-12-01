package nadiendev.kjsinfinityextras.compat.nuclearcraft.schema;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.ComponentValueMap;
import dev.latvian.mods.kubejs.recipe.schema.RecipeConstructor;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaType;
import dev.latvian.mods.kubejs.util.ListJS;
import dev.latvian.mods.rhino.Wrapper;
import igentuman.nc.recipe.FluidOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class MixedProcessorConstructor extends RecipeConstructor {
    private final List<RecipeKey<?>> extras;

    MixedProcessorConstructor(RecipeKey<?>... extras) {
        super(keys(extras));
        this.extras = List.of(extras);
    }

    private static List<RecipeKey<?>> keys(RecipeKey<?>[] extras) {
        List<RecipeKey<?>> list = new ArrayList<>();
        list.add(NCSchemas.MIXED_OUTPUTS);
        list.add(NCSchemas.MIXED_INPUTS);
        list.addAll(List.of(extras));
        return list;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void setValues(RecipeScriptContext cx, RecipeSchemaType type, ComponentValueMap from) {
        KubeRecipe recipe = cx.recipe();

        List<Object> itemOut = new ArrayList<>();
        List<Object> fluidOut = new ArrayList<>();
        split(from.get(NCSchemas.MIXED_OUTPUTS), itemOut, fluidOut);

        List<Object> itemIn = new ArrayList<>();
        List<Object> fluidIn = new ArrayList<>();
        split(from.get(NCSchemas.MIXED_INPUTS), itemIn, fluidIn);

        recipe.setValue(NCSchemas.ITEM_OUTPUTS, NCSchemas.ITEM_OUTPUTS.component.wrap(cx, itemOut));
        recipe.setValue(NCSchemas.FLUID_OUTPUTS, NCSchemas.FLUID_OUTPUTS.component.wrap(cx, fluidOut));
        recipe.setValue(NCSchemas.ITEM_INPUTS, NCSchemas.ITEM_INPUTS.component.wrap(cx, itemIn));
        recipe.setValue(NCSchemas.FLUID_INPUTS, NCSchemas.FLUID_INPUTS.component.wrap(cx, fluidIn));

        for (RecipeKey key : extras) {
            recipe.setValue(key, from.getValue(cx, key));
        }
    }

    private static void split(Object raw, List<Object> items, List<Object> fluids) {
        raw = Wrapper.unwrapped(raw);

        if (raw == null) {
            return;
        }

        for (Object entry : ListJS.orSelf(raw)) {
            Object value = Wrapper.unwrapped(entry);

            if (value == null) {
                continue;
            }

            if (isFluid(value)) {
                fluids.add(value);
            } else {
                items.add(value);
            }
        }
    }

    static boolean isFluid(Object value) {
        if (value instanceof FluidStack || value instanceof SizedFluidIngredient
            || value instanceof FluidIngredient || value instanceof FluidOutput) {
            return true;
        }

        if (value instanceof Map<?, ?> map) {
            return map.containsKey("fluid") || map.containsKey("amount");
        }

        if (value instanceof JsonObject json) {
            return json.has("fluid") || json.has("amount");
        }

        return false;
    }
}
