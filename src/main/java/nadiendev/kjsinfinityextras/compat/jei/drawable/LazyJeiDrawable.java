package nadiendev.kjsinfinityextras.compat.jei.drawable;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IJeiHelpers;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.jei.JeiState;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class LazyJeiDrawable implements IDrawable {
    private final Function<IJeiHelpers, IDrawable> factory;
    private final int fallbackWidth;
    private final int fallbackHeight;
    @Nullable
    private IDrawable delegate;
    @Nullable
    private IJeiHelpers createdWith;
    private boolean failed;

    public LazyJeiDrawable(Function<IJeiHelpers, IDrawable> factory, int fallbackWidth, int fallbackHeight) {
        this.factory = factory;
        this.fallbackWidth = fallbackWidth;
        this.fallbackHeight = fallbackHeight;
    }

    @Nullable
    private IDrawable get() {
        IJeiHelpers helpers = JeiState.helpers();

        if (helpers == null || failed) {
            return null;
        }

        if (delegate == null || createdWith != helpers) {
            try {
                delegate = factory.apply(helpers);
                createdWith = helpers;
            } catch (Throwable ex) {
                failed = true;
                KubeJSInfinityExtras.LOGGER.error("Could not create a JEI drawable", ex);
                return null;
            }
        }

        return delegate;
    }

    @Override
    public int getWidth() {
        IDrawable drawable = get();
        return drawable == null ? fallbackWidth : drawable.getWidth();
    }

    @Override
    public int getHeight() {
        IDrawable drawable = get();
        return drawable == null ? fallbackHeight : drawable.getHeight();
    }

    @Override
    public void draw(GuiGraphics graphics, int x, int y) {
        IDrawable drawable = get();

        if (drawable != null) {
            drawable.draw(graphics, x, y);
        }
    }
}
