package nadiendev.kjsinfinityextras.compat.jei.event;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import nadiendev.kjsinfinityextras.compat.jei.JeiState;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class JeiGuiHandlersKubeEvent extends JeiRegistrationKubeEvent<IGuiHandlerRegistration> {
    public JeiGuiHandlersKubeEvent(IGuiHandlerRegistration registration) {
        super(registration);
    }

    @Override
    @Nullable
    public IJeiHelpers getJeiHelpers() {
        return getRegistration().getJeiHelpers();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public JeiGuiHandlersKubeEvent clickArea(String screenClass, int x, int y, int width, int height, String... categories) {
        Class<? extends AbstractContainerScreen> guiClass;

        try {
            guiClass = Class.forName(screenClass).asSubclass(AbstractContainerScreen.class);
        } catch (Throwable ex) {
            ConsoleJS.CLIENT.warn("JEIEvents.registerGuiHandlers: '" + screenClass + "' is not a container screen class");
            return this;
        }

        List<RecipeType<?>> types = new ArrayList<>();

        for (String category : categories) {
            RecipeType<?> type = JeiState.recipeTypeOrWarn("JEIEvents.registerGuiHandlers", category);

            if (type != null) {
                types.add(type);
            }
        }

        if (!types.isEmpty()) {
            getRegistration().addRecipeClickArea((Class) guiClass, x, y, width, height, types.toArray(RecipeType<?>[]::new));
        }

        return this;
    }
}
