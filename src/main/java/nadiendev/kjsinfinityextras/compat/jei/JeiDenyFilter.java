package nadiendev.kjsinfinityextras.compat.jei;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import nadiendev.kjsinfinityextras.compat.jei.category.ScriptRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class JeiDenyFilter {
    private final Set<ResourceLocation> categories = new HashSet<>();
    private final Set<String> categoryNamespaces = new HashSet<>();
    private final List<JeiCallbacks.CategoryPredicate> categoryPredicates = new ArrayList<>();

    private final Map<ResourceLocation, List<JeiCallbacks.RecipePredicate>> recipesByCategory = new HashMap<>();
    private final Set<ResourceLocation> recipeIds = new HashSet<>();
    private final Set<String> recipeNamespaces = new HashSet<>();
    private final List<JeiCallbacks.RecipeFilter> recipeFilters = new ArrayList<>();

    private final Set<Object> reportedFailures = new HashSet<>();
    private int deniedCategories;
    private int deniedRecipes;

    public void denyCategory(ResourceLocation id) {
        categories.add(id);
    }

    public void denyCategoryNamespace(String namespace) {
        categoryNamespaces.add(namespace);
    }

    public void denyCategoryIf(JeiCallbacks.CategoryPredicate predicate) {
        categoryPredicates.add(predicate);
    }

    public void denyRecipes(ResourceLocation category, @Nullable JeiCallbacks.RecipePredicate predicate) {
        recipesByCategory.computeIfAbsent(category, k -> new ArrayList<>()).add(predicate);
    }

    public void denyRecipeId(ResourceLocation id) {
        recipeIds.add(id);
    }

    public void denyRecipeNamespace(String namespace) {
        recipeNamespaces.add(namespace);
    }

    public void denyRecipeIf(JeiCallbacks.RecipeFilter filter) {
        recipeFilters.add(filter);
    }

    public boolean isEmpty() {
        return categories.isEmpty() && categoryNamespaces.isEmpty() && categoryPredicates.isEmpty() && !hasRecipeRules();
    }

    private boolean hasRecipeRules() {
        return !recipesByCategory.isEmpty() || !recipeIds.isEmpty() || !recipeNamespaces.isEmpty() || !recipeFilters.isEmpty();
    }

    public boolean isCategoryDenied(@Nullable RecipeType<?> type) {
        return type != null && isCategoryDenied(type.getUid());
    }

    public boolean isCategoryDenied(ResourceLocation id) {
        if (categories.contains(id) || categoryNamespaces.contains(id.getNamespace())) {
            return true;
        }

        if (!categoryPredicates.isEmpty()) {
            String string = id.toString();

            for (JeiCallbacks.CategoryPredicate predicate : categoryPredicates) {
                try {
                    if (predicate.test(string)) {
                        return true;
                    }
                } catch (Throwable ex) {
                    reportOnce(predicate, "JEIEvents.denyCategories: denyIf callback failed for '" + string + "'", ex);
                }
            }
        }

        return false;
    }

    public void countDeniedCategory() {
        deniedCategories++;
    }

    public <T> List<T> filterRecipes(RecipeType<T> type, List<T> recipes, @Nullable IRecipeCategory<T> category) {
        if (recipes.isEmpty() || !hasRecipeRules()) {
            return recipes;
        }

        List<JeiCallbacks.RecipePredicate> typeRules = recipesByCategory.get(type.getUid());

        if (typeRules == null && recipeIds.isEmpty() && recipeNamespaces.isEmpty() && recipeFilters.isEmpty()) {
            return recipes;
        }

        if (typeRules != null && typeRules.contains(null)) {
            deniedRecipes += recipes.size();
            return List.of();
        }

        List<T> kept = new ArrayList<>(recipes.size());

        for (T recipe : recipes) {
            if (isRecipeDenied(type, recipe, category, typeRules)) {
                deniedRecipes++;
            } else {
                kept.add(recipe);
            }
        }

        return kept.size() == recipes.size() ? recipes : kept;
    }

    public <T> boolean isRecipeDenied(RecipeType<T> type, T recipe, @Nullable IRecipeCategory<T> category) {
        return hasRecipeRules() && isRecipeDenied(type, recipe, category, recipesByCategory.get(type.getUid()));
    }

    private <T> boolean isRecipeDenied(RecipeType<T> type, T recipe, @Nullable IRecipeCategory<T> category, @Nullable List<JeiCallbacks.RecipePredicate> typeRules) {
        ResourceLocation id = recipeId(recipe, category);

        if (id != null && (recipeIds.contains(id) || recipeNamespaces.contains(id.getNamespace()))) {
            return true;
        }

        String idString = id == null ? "" : id.toString();

        if (typeRules != null) {
            for (JeiCallbacks.RecipePredicate predicate : typeRules) {
                if (predicate == null) {
                    return true;
                }

                try {
                    if (predicate.test(idString, recipe)) {
                        return true;
                    }
                } catch (Throwable ex) {
                    reportOnce(predicate, "JEIEvents.denyRecipes: deny callback of '" + type.getUid() + "' failed for '" + idString + "'", ex);
                }
            }
        }

        if (!recipeFilters.isEmpty()) {
            String typeString = type.getUid().toString();

            for (JeiCallbacks.RecipeFilter filter : recipeFilters) {
                try {
                    if (filter.test(typeString, idString, recipe)) {
                        return true;
                    }
                } catch (Throwable ex) {
                    reportOnce(filter, "JEIEvents.denyRecipes: denyIf callback failed for '" + idString + "' in '" + typeString + "'", ex);
                }
            }
        }

        return false;
    }

    @Nullable
    public static <T> ResourceLocation recipeId(T recipe, @Nullable IRecipeCategory<T> category) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder.id();
        }

        if (recipe instanceof ScriptRecipe scriptRecipe) {
            return scriptRecipe.getId();
        }

        if (category != null) {
            try {
                return category.getRegistryName(recipe);
            } catch (Throwable ignored) {
                return null;
            }
        }

        return null;
    }

    public int deniedCategories() {
        return deniedCategories;
    }

    public int deniedRecipes() {
        return deniedRecipes;
    }

    private void reportOnce(Object key, String message, Throwable ex) {
        if (reportedFailures.add(key)) {
            ConsoleJS.CLIENT.error(message + ": " + ex);
        }
    }
}
