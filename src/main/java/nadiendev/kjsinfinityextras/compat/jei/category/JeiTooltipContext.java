package nadiendev.kjsinfinityextras.compat.jei.category;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.network.chat.Component;

public class JeiTooltipContext {
    public final ScriptRecipe recipe;
    public final IRecipeSlotsView slots;
    public final double mouseX;
    public final double mouseY;
    public final ITooltipBuilder tooltip;

    public JeiTooltipContext(ScriptRecipe recipe, IRecipeSlotsView slots, double mouseX, double mouseY, ITooltipBuilder tooltip) {
        this.recipe = recipe;
        this.slots = slots;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.tooltip = tooltip;
    }

    public boolean isHovered(int x, int y, int w, int h) {
        return mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h;
    }

    public JeiTooltipContext add(Component line) {
        if (line != null) {
            tooltip.add(line);
        }

        return this;
    }
}
