package nadiendev.kjsinfinityextras.compat.jei.drawable;

import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public class CompoundDrawable implements IDrawable {
    private record Part(IDrawable drawable, int x, int y) {
    }

    private final List<Part> parts = new ArrayList<>();
    private int width = -1;
    private int height = -1;

    public CompoundDrawable add(IDrawable drawable, int x, int y) {
        if (drawable != null) {
            parts.add(new Part(drawable, x, y));
        }

        return this;
    }

    public CompoundDrawable add(IDrawable drawable) {
        return add(drawable, 0, 0);
    }

    public CompoundDrawable size(int width, int height) {
        if (width > 0 && height > 0) {
            this.width = width;
            this.height = height;
        }

        return this;
    }

    @Override
    public int getWidth() {
        if (width > 0) {
            return width;
        }

        int w = 0;

        for (Part part : parts) {
            w = Math.max(w, part.x() + part.drawable().getWidth());
        }

        return w;
    }

    @Override
    public int getHeight() {
        if (height > 0) {
            return height;
        }

        int h = 0;

        for (Part part : parts) {
            h = Math.max(h, part.y() + part.drawable().getHeight());
        }

        return h;
    }

    @Override
    public void draw(GuiGraphics graphics, int x, int y) {
        for (Part part : parts) {
            part.drawable().draw(graphics, x + part.x(), y + part.y());
        }
    }
}
