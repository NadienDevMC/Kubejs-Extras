package nadiendev.kjsinfinityextras.compat.jei;

import nadiendev.kjsinfinityextras.compat.jei.category.JeiDrawContext;
import nadiendev.kjsinfinityextras.compat.jei.category.JeiLayoutContext;
import nadiendev.kjsinfinityextras.compat.jei.category.JeiTooltipContext;
import nadiendev.kjsinfinityextras.compat.jei.category.ScriptRecipe;

public final class JeiCallbacks {
    private JeiCallbacks() {
    }

    @FunctionalInterface
    public interface Draw {
        void draw(JeiDrawContext ctx);
    }

    @FunctionalInterface
    public interface Tooltip {
        void tooltip(JeiTooltipContext ctx);
    }

    @FunctionalInterface
    public interface Layout {
        void layout(JeiLayoutContext ctx);
    }

    @FunctionalInterface
    public interface RecipeMapper {
        void map(Object recipe, ScriptRecipe out);
    }

    @FunctionalInterface
    public interface RecipePredicate {
        boolean test(String id, Object recipe);
    }

    @FunctionalInterface
    public interface RecipeFilter {
        boolean test(String category, String id, Object recipe);
    }

    @FunctionalInterface
    public interface CategoryPredicate {
        boolean test(String id);
    }
}
