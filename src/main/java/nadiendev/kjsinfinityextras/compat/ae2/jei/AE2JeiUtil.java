package nadiendev.kjsinfinityextras.compat.ae2.jei;

import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.ITextWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

final class AE2JeiUtil {
    static final int TEXT_COLOR = 0xFF7E7E7E;

    static final long FLUID_AMOUNT = 1000;

    private AE2JeiUtil() {
    }

    static ITextWidget label(IRecipeExtrasBuilder builder, Component text, int x, int y, int width) {
        return builder.addText(text, width, 10)
                .setPosition(x, y)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(TEXT_COLOR)
                .setShadow(false);
    }

    @Nullable
    static Fluid sourceFluid(@Nullable Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return null;
        }

        return fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid;
    }

    @Nullable
    static Fluid blockFluid(@Nullable Block block) {
        if (block == null) {
            return null;
        }

        return sourceFluid(block.defaultBlockState().getFluidState().getType());
    }

    static boolean hasBlockOrFluid(@Nullable Block block, @Nullable Fluid fluid) {
        if (sourceFluid(fluid) != null) {
            return true;
        }

        return block != null && (block.asItem() != Items.AIR || blockFluid(block) != null);
    }

    static void addBlockOrFluid(IIngredientAcceptor<?> slot, @Nullable Block block, @Nullable Fluid fluid) {
        Fluid source = sourceFluid(fluid);
        if (source != null) {
            slot.addFluidStack(source, FLUID_AMOUNT);
            return;
        }

        if (block == null) {
            return;
        }

        if (block.asItem() != Items.AIR) {
            slot.addItemLike(block);
            return;
        }

        Fluid blockFluid = blockFluid(block);
        if (blockFluid != null) {
            slot.addFluidStack(blockFluid, FLUID_AMOUNT);
        }
    }
}
