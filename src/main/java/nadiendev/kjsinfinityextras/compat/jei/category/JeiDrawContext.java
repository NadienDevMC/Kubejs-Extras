package nadiendev.kjsinfinityextras.compat.jei.category;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class JeiDrawContext {
    public final ScriptRecipe recipe;
    public final IRecipeSlotsView slots;
    public final GuiGraphics graphics;
    public final double mouseX;
    public final double mouseY;
    public final int width;
    public final int height;

    public JeiDrawContext(ScriptRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY, int width, int height) {
        this.recipe = recipe;
        this.slots = slots;
        this.graphics = graphics;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.width = width;
        this.height = height;
    }

    public Font getFont() {
        return Minecraft.getInstance().font;
    }

    public boolean isHovered(int x, int y, int w, int h) {
        return mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h;
    }

    public JeiDrawContext drawable(IDrawable drawable, int x, int y) {
        if (drawable != null) {
            drawable.draw(graphics, x, y);
        }

        return this;
    }

    public JeiDrawContext text(Component text, int x, int y) {
        return text(text, x, y, 0xFF404040, false);
    }

    public JeiDrawContext text(Component text, int x, int y, int color) {
        return text(text, x, y, color, false);
    }

    public JeiDrawContext text(Component text, int x, int y, int color, boolean shadow) {
        if (text != null) {
            graphics.drawString(getFont(), text, x, y, opaque(color), shadow);
        }

        return this;
    }

    public JeiDrawContext centeredText(Component text, int centerX, int y, int color) {
        if (text != null) {
            graphics.drawString(getFont(), text, centerX - getFont().width(text) / 2, y, opaque(color), false);
        }

        return this;
    }

    public JeiDrawContext rightText(Component text, int rightX, int y, int color) {
        if (text != null) {
            graphics.drawString(getFont(), text, rightX - getFont().width(text), y, opaque(color), false);
        }

        return this;
    }

    public JeiDrawContext item(ItemStack stack, int x, int y) {
        if (stack != null && !stack.isEmpty()) {
            graphics.renderItem(stack, x, y);
            graphics.renderItemDecorations(getFont(), stack, x, y);
        }

        return this;
    }

    public JeiDrawContext fill(int x, int y, int w, int h, int argb) {
        graphics.fill(x, y, x + w, y + h, argb);
        return this;
    }

    static int opaque(int color) {
        return (color & 0xFF000000) == 0 ? color | 0xFF000000 : color;
    }
}
