package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class RecipeMakerJei {
    private RecipeMakerJei() {
    }

    public static void register(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(KubeRecipeMakerScreen.class, new GhostHandler());
    }

    record Dropped(String id, long amount, boolean chemical) {
    }

    static Dropped dropped(ITypedIngredient<?> ingredient) {
        Optional<FluidStack> fluid = ingredient.getIngredient(NeoForgeTypes.FLUID_STACK);

        if (fluid.isEmpty()) {
            fluid = ingredient.getItemStack().filter(stack -> !stack.isEmpty()).flatMap(RecipeMakerJei::contained);
        }

        if (fluid.isPresent() && !fluid.get().isEmpty()) {
            return new Dropped(BuiltInRegistries.FLUID.getKey(fluid.get().getFluid()).toString(), fluid.get().getAmount(), false);
        }

        if (ModList.get().isLoaded("mekanism")) {
            try {
                return MekanismRecipeMakerJei.dropped(ingredient);
            } catch (Throwable ignored) {
            }
        }

        return null;
    }

    private static Optional<FluidStack> contained(ItemStack stack) {
        try {
            return FluidUtil.getFluidContained(stack);
        } catch (Throwable ex) {
            return Optional.empty();
        }
    }

    private static final class GhostHandler implements IGhostIngredientHandler<KubeRecipeMakerScreen> {
        @Override
        public <I> List<Target<I>> getTargetsTyped(KubeRecipeMakerScreen gui, ITypedIngredient<I> ingredient, boolean doStart) {
            Dropped dropped = dropped(ingredient);

            if (dropped == null) {
                return List.of();
            }

            List<Target<I>> targets = new ArrayList<>();

            for (KubeRecipeMakerScreen.GhostField field : gui.ghostFields()) {
                EditBox box = field.box();

                if (box.visible && field.chemical() == dropped.chemical()) {
                    Rect2i area = new Rect2i(box.getX(), box.getY(), box.getWidth(), box.getHeight());
                    targets.add(new Target<>() {
                        @Override
                        public Rect2i getArea() {
                            return area;
                        }

                        @Override
                        public void accept(I value) {
                            field.drop(dropped.id(), dropped.amount());
                        }
                    });
                }
            }

            return targets;
        }

        @Override
        public void onComplete() {
        }
    }
}
