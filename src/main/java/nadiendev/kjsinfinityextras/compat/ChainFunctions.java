package nadiendev.kjsinfinityextras.compat;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.IgnoreComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.schema.function.RecipeFunctionInstance;
import dev.latvian.mods.kubejs.recipe.schema.function.ResolvedRecipeSchemaFunction;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.Wrapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

public final class ChainFunctions {
    private ChainFunctions() {
    }

    public static RecipeFunctionInstance function(String name, int arguments, BiConsumer<RecipeScriptContext, List<Object>> body) {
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

    public static Object arg(List<Object> args, int index) {
        Object o = index < args.size() ? args.get(index) : null;

        while (o instanceof Wrapper w) {
            o = w.unwrap();
        }

        return o;
    }

    public static List<Number> numbers(List<Object> args, int from) {
        List<Number> list = new ArrayList<>();

        for (int i = from; i < args.size(); i++) {
            if (arg(args, i) instanceof Number n) {
                list.add(n);
            } else {
                break;
            }
        }

        return list;
    }

    public static <T> void append(KubeRecipe recipe, RecipeKey<List<T>> key, T value) {
        List<T> current = recipe.getValue(key);
        List<T> list = current == null ? new ArrayList<>() : new ArrayList<>(current);
        list.add(value);
        recipe.setValue(key, list);
    }
}
