package nadiendev.kjsinfinityextras.compat.jei.event;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeRegistration;
import nadiendev.kjsinfinityextras.compat.jei.JeiState;
import nadiendev.kjsinfinityextras.compat.jei.category.ScriptCategory;
import nadiendev.kjsinfinityextras.compat.jei.category.ScriptRecipe;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JeiRecipesKubeEvent extends JeiRegistrationKubeEvent<IRecipeRegistration> {
    private final Map<ResourceLocation, List<ScriptRecipe>> added = new LinkedHashMap<>();

    public JeiRecipesKubeEvent(IRecipeRegistration registration) {
        super(registration);
    }

    @Override
    @Nullable
    public IJeiHelpers getJeiHelpers() {
        return getRegistration().getJeiHelpers();
    }

    public ScriptRecipe add(String category) {
        ScriptRecipe recipe = new ScriptRecipe();
        ResourceLocation location = category == null ? null : ResourceLocation.tryParse(category.contains(":") ? category : "kubejs:" + category);

        if (location == null || JeiState.scriptCategory(location) == null) {
            if (location == null || !JeiState.filter().isCategoryDenied(location)) {
                ConsoleJS.CLIENT.warn("JEIEvents.registerRecipes: '" + category + "' is not a script category; the recipe is ignored");
            }

            return recipe;
        }

        added.computeIfAbsent(location, k -> new ArrayList<>()).add(recipe);
        return recipe;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public JeiRecipesKubeEvent addRaw(String category, List<Object> recipes) {
        RecipeType type = JeiState.recipeTypeOrWarn("JEIEvents.registerRecipes", category);

        if (type == null || recipes == null || recipes.isEmpty()) {
            return this;
        }

        List<Object> valid = new ArrayList<>(recipes.size());

        for (Object recipe : recipes) {
            if (type.getRecipeClass().isInstance(recipe)) {
                valid.add(recipe);
            } else {
                ConsoleJS.CLIENT.warn("JEIEvents.registerRecipes: " + recipe + " is not a " + type.getRecipeClass().getSimpleName() + " (category '" + category + "')");
            }
        }

        if (!valid.isEmpty()) {
            try {
                getRegistration().addRecipes(type, valid);
            } catch (Throwable ex) {
                ConsoleJS.CLIENT.error("JEIEvents.registerRecipes: could not add recipes to '" + category + "': " + ex);
            }
        }

        return this;
    }

    public void flush() {
        for (Map.Entry<ResourceLocation, List<ScriptRecipe>> entry : added.entrySet()) {
            ScriptCategory category = JeiState.scriptCategory(entry.getKey());

            if (category != null) {
                getRegistration().addRecipes(category.getRecipeType(), entry.getValue());
            }
        }

        added.clear();
    }
}
