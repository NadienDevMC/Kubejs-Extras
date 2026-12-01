package nadiendev.kjsinfinityextras.compat.jei.drawable;

import mezz.jei.api.gui.ITickTimer;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import net.minecraft.client.gui.GuiGraphics;

public class AnimatedDrawable implements IDrawableAnimated {
    private final IDrawableStatic drawable;
    private final ITickTimer timer;
    private final StartDirection direction;

    public AnimatedDrawable(IDrawableStatic drawable, ITickTimer timer, StartDirection direction) {
        this.drawable = drawable;
        this.timer = timer;
        this.direction = direction;
    }

    @Override
    public int getWidth() {
        return drawable.getWidth();
    }

    @Override
    public int getHeight() {
        return drawable.getHeight();
    }

    @Override
    public void draw(GuiGraphics graphics, int x, int y) {
        int max = Math.max(1, timer.getMaxValue());
        float progress = Math.max(0, Math.min(1, timer.getValue() / (float) max));
        int w = getWidth();
        int h = getHeight();

        switch (direction) {
            case LEFT -> drawable.draw(graphics, x, y, 0, 0, 0, w - Math.round(w * progress));
            case RIGHT -> drawable.draw(graphics, x, y, 0, 0, w - Math.round(w * progress), 0);
            case TOP -> drawable.draw(graphics, x, y, 0, h - Math.round(h * progress), 0, 0);
            case BOTTOM -> drawable.draw(graphics, x, y, h - Math.round(h * progress), 0, 0, 0);
        }
    }
}
