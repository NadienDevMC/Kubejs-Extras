package nadiendev.kjsinfinityextras.compat;

import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.IgnoreComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.function.RecipeFunctionInstance;
import dev.latvian.mods.kubejs.recipe.schema.function.ResolvedRecipeSchemaFunction;
import dev.latvian.mods.kubejs.script.ConsoleJS;

import java.util.ArrayList;
import java.util.List;

public record SafeAddToListFunction<T>(String name, RecipeKey<List<T>> key) implements ResolvedRecipeSchemaFunction {
    private static final List<RecipeComponent<?>> ARGUMENTS = List.of(IgnoreComponent.INSTANCE);

    public static <T> RecipeSchema add(RecipeSchema schema, String name, RecipeKey<List<T>> key) {
        return schema.function(new RecipeFunctionInstance(name, ARGUMENTS, new SafeAddToListFunction<>(name, key)));
    }

    @Override
    public List<RecipeComponent<?>> arguments() {
        return ARGUMENTS;
    }

    @Override
    public void execute(RecipeScriptContext cx, List<Object> args) {
        KubeRecipe recipe = cx.recipe();

        try {
            List<T> current = recipe.getValue(key);
            List<T> list = current == null ? new ArrayList<>() : new ArrayList<>(current);
            list.addAll(key.component.wrap(cx, args.isEmpty() ? null : args.getFirst()));
            recipe.setValue(key, list);
        } catch (Exception ex) {
            ConsoleJS.SERVER.error("." + name + "(" + (args.isEmpty() ? "" : args.getFirst()) + ") failed on "
                + recipe.type.id + " recipe: " + ex.getMessage());
        }
    }
}
