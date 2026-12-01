package nadiendev.kjsinfinityextras.compat.jei.event;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import nadiendev.kjsinfinityextras.compat.jei.JeiState;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public class JeiCatalystsKubeEvent extends JeiRegistrationKubeEvent<IRecipeCatalystRegistration> {
    public JeiCatalystsKubeEvent(IRecipeCatalystRegistration registration) {
        super(registration);
    }

    @Override
    @Nullable
    public IJeiHelpers getJeiHelpers() {
        return getRegistration().getJeiHelpers();
    }

    public JeiCatalystsKubeEvent add(ItemStack stack, String... categories) {
        if (stack == null || stack.isEmpty()) {
            ConsoleJS.CLIENT.warn("JEIEvents.registerCatalysts: empty catalyst item");
            return this;
        }

        for (String category : categories) {
            RecipeType<?> type = JeiState.recipeTypeOrWarn("JEIEvents.registerCatalysts", category);

            if (type != null) {
                getRegistration().addRecipeCatalyst(stack, type);
            }
        }

        return this;
    }

    public JeiCatalystsKubeEvent addFluid(FluidStack stack, String... categories) {
        if (stack == null || stack.isEmpty()) {
            ConsoleJS.CLIENT.warn("JEIEvents.registerCatalysts: empty catalyst fluid");
            return this;
        }

        for (String category : categories) {
            RecipeType<?> type = JeiState.recipeTypeOrWarn("JEIEvents.registerCatalysts", category);

            if (type != null) {
                getRegistration().addRecipeCatalyst(NeoForgeTypes.FLUID_STACK, stack, type);
            }
        }

        return this;
    }
}
