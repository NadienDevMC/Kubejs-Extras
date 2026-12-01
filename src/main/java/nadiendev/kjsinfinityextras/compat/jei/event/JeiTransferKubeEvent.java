package nadiendev.kjsinfinityextras.compat.jei.event;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import nadiendev.kjsinfinityextras.compat.jei.JeiState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class JeiTransferKubeEvent extends JeiRegistrationKubeEvent<IRecipeTransferRegistration> {
    public JeiTransferKubeEvent(IRecipeTransferRegistration registration) {
        super(registration);
    }

    @Override
    @Nullable
    public IJeiHelpers getJeiHelpers() {
        return getRegistration().getJeiHelpers();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public JeiTransferKubeEvent add(String menuClass, String menuType, String category, int recipeSlotStart, int recipeSlotCount, int inventorySlotStart, int inventorySlotCount) {
        RecipeType<?> type = JeiState.recipeTypeOrWarn("JEIEvents.registerTransferHandlers", category);

        if (type == null) {
            return this;
        }

        Class<? extends AbstractContainerMenu> containerClass;

        try {
            containerClass = Class.forName(menuClass).asSubclass(AbstractContainerMenu.class);
        } catch (Throwable ex) {
            ConsoleJS.CLIENT.warn("JEIEvents.registerTransferHandlers: '" + menuClass + "' is not a menu class");
            return this;
        }

        MenuType<?> menu = null;

        if (menuType != null && !menuType.isEmpty()) {
            ResourceLocation menuId = ResourceLocation.tryParse(menuType);
            menu = menuId == null ? null : BuiltInRegistries.MENU.get(menuId);

            if (menu == null) {
                ConsoleJS.CLIENT.warn("JEIEvents.registerTransferHandlers: unknown menu type '" + menuType + "'");
                return this;
            }
        }

        try {
            getRegistration().addRecipeTransferHandler((Class) containerClass, (MenuType) menu, (RecipeType) type, recipeSlotStart, recipeSlotCount, inventorySlotStart, inventorySlotCount);
        } catch (Throwable ex) {
            ConsoleJS.CLIENT.error("JEIEvents.registerTransferHandlers: could not add the handler for '" + category + "': " + ex);
        }

        return this;
    }
}
