package nadiendev.kjsinfinityextras.compat.jei.event;

import dev.latvian.mods.kubejs.event.KubeEvent;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IIngredientManager;
import nadiendev.kjsinfinityextras.compat.jei.JeiState;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class JeiKubeEvent implements KubeEvent {
    @Nullable
    public IJeiHelpers getJeiHelpers() {
        return JeiState.helpers();
    }

    @Nullable
    public IGuiHelper getGuiHelper() {
        IJeiHelpers helpers = getJeiHelpers();
        return helpers == null ? null : helpers.getGuiHelper();
    }

    @Nullable
    public IIngredientManager getIngredientManager() {
        IJeiHelpers helpers = getJeiHelpers();
        return helpers == null ? null : helpers.getIngredientManager();
    }

    @Nullable
    public RecipeType<?> recipeType(ResourceLocation id) {
        return JeiState.recipeTypeOrWarn("JEIEvents", id);
    }

    public boolean isEarlyDeny() {
        return JeiState.isHooked();
    }
}
