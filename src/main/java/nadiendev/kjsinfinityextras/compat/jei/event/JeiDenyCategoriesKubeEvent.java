package nadiendev.kjsinfinityextras.compat.jei.event;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import nadiendev.kjsinfinityextras.compat.jei.JeiCallbacks;
import nadiendev.kjsinfinityextras.compat.jei.JeiDenyFilter;
import net.minecraft.resources.ResourceLocation;

public class JeiDenyCategoriesKubeEvent extends JeiKubeEvent {
    private final JeiDenyFilter filter;

    public JeiDenyCategoriesKubeEvent(JeiDenyFilter filter) {
        this.filter = filter;
    }

    public JeiDenyCategoriesKubeEvent deny(String... ids) {
        for (String id : ids) {
            ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id);

            if (location == null) {
                ConsoleJS.CLIENT.warn("JEIEvents.denyCategories: invalid category id '" + id + "'");
            } else {
                filter.denyCategory(location);
            }
        }

        return this;
    }

    public JeiDenyCategoriesKubeEvent denyNamespace(String... namespaces) {
        for (String namespace : namespaces) {
            if (namespace != null && !namespace.isEmpty()) {
                filter.denyCategoryNamespace(namespace);
            }
        }

        return this;
    }

    public JeiDenyCategoriesKubeEvent denyIf(JeiCallbacks.CategoryPredicate predicate) {
        if (predicate != null) {
            filter.denyCategoryIf(predicate);
        }

        return this;
    }
}
