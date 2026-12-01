package nadiendev.kjsinfinityextras.compat.jei.drawable;

import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public class ItemDrawable implements IDrawable {
    private final ItemStack stack;
    private float scale = 1F;
    private boolean decorations = true;

    public ItemDrawable(ItemStack stack) {
        this.stack = stack == null ? ItemStack.EMPTY : stack;
    }

    public ItemDrawable scale(float scale) {
        if (scale > 0F) {
            this.scale = scale;
        }

        return this;
    }

    public ItemDrawable noDecorations() {
        this.decorations = false;
        return this;
    }

    @Override
    public int getWidth() {
        return Math.round(16 * scale);
    }

    @Override
    public int getHeight() {
        return Math.round(16 * scale);
    }

    @Override
    public void draw(GuiGraphics graphics, int x, int y) {
        if (stack.isEmpty()) {
            return;
        }

        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1F);
        graphics.renderItem(stack, 0, 0);

        if (decorations) {
            graphics.renderItemDecorations(Minecraft.getInstance().font, stack, 0, 0);
        }

        graphics.pose().popPose();
    }
}
