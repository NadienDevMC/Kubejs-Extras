package nadiendev.kjsinfinityextras.compat.jei.drawable;

import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class TextDrawable implements IDrawable {
    private final Component text;
    private int color = 0xFF404040;
    private boolean shadow;

    public TextDrawable(Component text) {
        this.text = text == null ? Component.empty() : text;
    }

    public TextDrawable color(int color) {
        this.color = (color & 0xFF000000) == 0 ? color | 0xFF000000 : color;
        return this;
    }

    public TextDrawable shadow() {
        this.shadow = true;
        return this;
    }

    @Override
    public int getWidth() {
        return Minecraft.getInstance().font.width(text);
    }

    @Override
    public int getHeight() {
        return Minecraft.getInstance().font.lineHeight;
    }

    @Override
    public void draw(GuiGraphics graphics, int x, int y) {
        graphics.drawString(Minecraft.getInstance().font, text, x, y, color, shadow);
    }
}
