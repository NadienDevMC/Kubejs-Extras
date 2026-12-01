package nadiendev.kjsinfinityextras.compat.jei.event;

import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IAdvancedSearchRegistration;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IIngredientAliasRegistration;
import mezz.jei.api.registration.IModInfoRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRuntimeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IJeiFeatures;
import nadiendev.kjsinfinityextras.compat.jei.JeiState;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public class JeiRegistrationKubeEvent<R> extends JeiKubeEvent {
    private final R registration;

    public JeiRegistrationKubeEvent(R registration) {
        this.registration = registration;
    }

    public R getRegistration() {
        return registration;
    }

    public static class Configure extends JeiRegistrationKubeEvent<IJeiFeatures> {
        public Configure(IJeiFeatures registration) {
            super(registration);
        }

        public Configure disableInventoryEffectRendererGuiHandler() {
            getRegistration().disableInventoryEffectRendererGuiHandler();
            return this;
        }
    }

    public static class ItemSubtypes extends JeiRegistrationKubeEvent<ISubtypeRegistration> {
        public ItemSubtypes(ISubtypeRegistration registration) {
            super(registration);
        }
    }

    public static class FluidSubtypes extends JeiRegistrationKubeEvent<ISubtypeRegistration> {
        private final IPlatformFluidHelper<?> fluidHelper;

        public FluidSubtypes(ISubtypeRegistration registration, IPlatformFluidHelper<?> fluidHelper) {
            super(registration);
            this.fluidHelper = fluidHelper;
        }

        public IPlatformFluidHelper<?> getFluidHelper() {
            return fluidHelper;
        }
    }

    public static class Ingredients extends JeiRegistrationKubeEvent<IModIngredientRegistration> {
        public Ingredients(IModIngredientRegistration registration) {
            super(registration);
        }
    }

    public static class ExtraIngredients extends JeiRegistrationKubeEvent<IExtraIngredientRegistration> {
        public ExtraIngredients(IExtraIngredientRegistration registration) {
            super(registration);
        }

        public ExtraIngredients addItems(ItemStack... stacks) {
            List<ItemStack> list = Arrays.stream(stacks).filter(s -> s != null && !s.isEmpty()).toList();

            if (!list.isEmpty()) {
                getRegistration().addExtraItemStacks(list);
            }

            return this;
        }

        public ExtraIngredients addFluids(FluidStack... stacks) {
            List<FluidStack> list = Arrays.stream(stacks).filter(s -> s != null && !s.isEmpty()).toList();

            if (!list.isEmpty()) {
                getRegistration().addExtraIngredients(NeoForgeTypes.FLUID_STACK, list);
            }

            return this;
        }
    }

    public static class IngredientAliases extends JeiRegistrationKubeEvent<IIngredientAliasRegistration> {
        public IngredientAliases(IIngredientAliasRegistration registration) {
            super(registration);
        }
    }

    public static class AdvancedSearch extends JeiRegistrationKubeEvent<IAdvancedSearchRegistration> {
        public AdvancedSearch(IAdvancedSearchRegistration registration) {
            super(registration);
        }
    }

    public static class ModInfo extends JeiRegistrationKubeEvent<IModInfoRegistration> {
        public ModInfo(IModInfoRegistration registration) {
            super(registration);
        }
    }

    public static class VanillaCategoryExtensions extends JeiRegistrationKubeEvent<IVanillaCategoryExtensionRegistration> {
        public VanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
            super(registration);
        }

        @Override
        @Nullable
        public IJeiHelpers getJeiHelpers() {
            return getRegistration().getJeiHelpers();
        }
    }

    public static class Advanced extends JeiRegistrationKubeEvent<IAdvancedRegistration> {
        public Advanced(IAdvancedRegistration registration) {
            super(registration);
        }

        @Override
        @Nullable
        public IJeiHelpers getJeiHelpers() {
            return getRegistration().getJeiHelpers();
        }
    }

    public static class Runtime extends JeiRegistrationKubeEvent<IRuntimeRegistration> {
        public Runtime(IRuntimeRegistration registration) {
            super(registration);
        }

        @Override
        @Nullable
        public IJeiHelpers getJeiHelpers() {
            return getRegistration().getJeiHelpers();
        }
    }

    public static class RuntimeUnavailable extends JeiKubeEvent {
        @Override
        @Nullable
        public IJeiHelpers getJeiHelpers() {
            return JeiState.helpers();
        }
    }
}
