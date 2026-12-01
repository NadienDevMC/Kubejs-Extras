package nadiendev.kjsinfinityextras.compat.jei.event;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import nadiendev.kjsinfinityextras.compat.jei.JeiCallbacks;
import nadiendev.kjsinfinityextras.compat.jei.JeiDenyFilter;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class JeiDenyRecipesKubeEvent extends JeiKubeEvent {
    private final JeiDenyFilter filter;

    public JeiDenyRecipesKubeEvent(JeiDenyFilter filter) {
        this.filter = filter;
    }

    public JeiDenyRecipesKubeEvent deny(String category) {
        return deny(category, null);
    }

    public JeiDenyRecipesKubeEvent deny(String category, @Nullable JeiCallbacks.RecipePredicate predicate) {
        ResourceLocation location = parse(category);

        if (location != null) {
            filter.denyRecipes(location, predicate);
        }

        return this;
    }

    public JeiDenyRecipesKubeEvent denyId(String... ids) {
        for (String id : ids) {
            ResourceLocation location = parse(id);

            if (location != null) {
                filter.denyRecipeId(location);
            }
        }

        return this;
    }

    public JeiDenyRecipesKubeEvent denyNamespace(String... namespaces) {
        for (String namespace : namespaces) {
            if (namespace != null && !namespace.isEmpty()) {
                filter.denyRecipeNamespace(namespace);
            }
        }

        return this;
    }

    public JeiDenyRecipesKubeEvent denyIf(JeiCallbacks.RecipeFilter filter) {
        if (filter != null) {
            this.filter.denyRecipeIf(filter);
        }

        return this;
    }

    @Nullable
    private static ResourceLocation parse(@Nullable String id) {
        ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id);

        if (location == null) {
            ConsoleJS.CLIENT.warn("JEIEvents.denyRecipes: invalid id '" + id + "'");
        }

        return location;
    }
}
