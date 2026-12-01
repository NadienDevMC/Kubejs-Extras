package nadiendev.kjsinfinityextras.compat.jei.drawable;

import mezz.jei.api.gui.drawable.IDrawableStatic;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class TextureDrawable implements IDrawableStatic {
    private final ResourceLocation texture;
    private final int u;
    private final int v;
    private final int width;
    private final int height;
    private int textureWidth = 256;
    private int textureHeight = 256;

    public TextureDrawable(ResourceLocation texture, int u, int v, int width, int height) {
        this.texture = texture;
        this.u = u;
        this.v = v;
        this.width = Math.max(0, width);
        this.height = Math.max(0, height);
    }

    public TextureDrawable textureSize(int width, int height) {
        if (width > 0 && height > 0) {
            this.textureWidth = width;
            this.textureHeight = height;
        }

        return this;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public void draw(GuiGraphics graphics, int x, int y) {
        draw(graphics, x, y, 0, 0, 0, 0);
    }

    @Override
    public void draw(GuiGraphics graphics, int x, int y, int maskTop, int maskBottom, int maskLeft, int maskRight) {
        int w = width - maskLeft - maskRight;
        int h = height - maskTop - maskBottom;

        if (w <= 0 || h <= 0) {
            return;
        }

        graphics.blit(texture, x + maskLeft, y + maskTop, u + maskLeft, v + maskTop, w, h, textureWidth, textureHeight);
    }
}
