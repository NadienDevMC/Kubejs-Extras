package nadiendev.kjsinfinityextras.compat.jei;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import nadiendev.kjsinfinityextras.compat.jei.category.ScriptCategory;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class JeiState {
    @Nullable
    private static IJeiHelpers helpers;
    @Nullable
    private static IJeiRuntime runtime;
    private static JeiDenyFilter filter = new JeiDenyFilter();

    private static final Map<ResourceLocation, IRecipeCategory<?>> CATEGORIES = new LinkedHashMap<>();

    private static final List<ScriptCategory> SCRIPT_CATEGORIES = new ArrayList<>();

    private static boolean hooked;

    private JeiState() {
    }

    static void startSession(JeiDenyFilter newFilter, boolean isHooked) {
        filter = newFilter;
        hooked = isHooked;
        CATEGORIES.clear();
        SCRIPT_CATEGORIES.clear();
    }

    public static JeiDenyFilter filter() {
        return filter;
    }

    public static boolean isHooked() {
        return hooked;
    }

    @Nullable
    public static IJeiHelpers helpers() {
        return helpers;
    }

    static void setHelpers(@Nullable IJeiHelpers value) {
        if (value != null) {
            helpers = value;
        }
    }

    @Nullable
    public static IJeiRuntime runtime() {
        return runtime;
    }

    static void setRuntime(@Nullable IJeiRuntime value) {
        runtime = value;

        if (value != null) {
            helpers = value.getJeiHelpers();
        }
    }

    static void addCategory(IRecipeCategory<?> category) {
        CATEGORIES.put(category.getRecipeType().getUid(), category);
    }

    public static void addScriptCategory(ScriptCategory category) {
        SCRIPT_CATEGORIES.add(category);
    }

    public static List<ScriptCategory> scriptCategories() {
        return SCRIPT_CATEGORIES;
    }

    @Nullable
    public static ScriptCategory scriptCategory(ResourceLocation id) {
        for (ScriptCategory category : SCRIPT_CATEGORIES) {
            if (category.getRecipeType().getUid().equals(id)) {
                return category;
            }
        }

        return null;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public static <T> IRecipeCategory<T> category(RecipeType<T> type) {
        return (IRecipeCategory<T>) CATEGORIES.get(type.getUid());
    }

    @Nullable
    public static RecipeType<?> recipeType(@Nullable ResourceLocation id) {
        if (id == null) {
            return null;
        }

        IJeiRuntime currentRuntime = runtime;

        if (currentRuntime != null) {
            Optional<RecipeType<?>> type = currentRuntime.getRecipeManager().getRecipeType(id);

            if (type.isPresent()) {
                return type.get();
            }
        }

        IRecipeCategory<?> category = CATEGORIES.get(id);

        if (category != null) {
            return category.getRecipeType();
        }

        IJeiHelpers currentHelpers = helpers;

        if (currentHelpers != null) {
            try {
                return currentHelpers.getRecipeType(id).orElse(null);
            } catch (Throwable ignored) {
                return null;
            }
        }

        return null;
    }

    @Nullable
    public static RecipeType<?> recipeTypeOrWarn(String where, @Nullable Object id) {
        ResourceLocation location = parseCategoryId(id);

        if (location == null) {
            ConsoleJS.CLIENT.warn(where + ": invalid category id '" + id + "'");
            return null;
        }

        if (filter.isCategoryDenied(location)) {
            return null;
        }

        RecipeType<?> type = recipeType(location);

        if (type == null) {
            ConsoleJS.CLIENT.warn(where + ": unknown JEI category '" + location + "'");
        }

        return type;
    }

    @Nullable
    public static ResourceLocation parseCategoryId(@Nullable Object id) {
        if (id == null) {
            return null;
        }

        if (id instanceof ResourceLocation location) {
            return location;
        }

        String string = id.toString();

        if (!string.contains(":")) {
            ResourceLocation kubejs = ResourceLocation.tryBuild("kubejs", string);

            if (kubejs != null && scriptCategory(kubejs) != null) {
                return kubejs;
            }
        }

        return ResourceLocation.tryParse(string);
    }

    public static List<ResourceLocation> knownCategoryIds() {
        IJeiRuntime currentRuntime = runtime;

        if (currentRuntime != null) {
            List<ResourceLocation> ids = new ArrayList<>();
            currentRuntime.getRecipeManager().createRecipeCategoryLookup().includeHidden().get()
                .forEach(category -> ids.add(category.getRecipeType().getUid()));
            return ids;
        }

        return new ArrayList<>(CATEGORIES.keySet());
    }
}
