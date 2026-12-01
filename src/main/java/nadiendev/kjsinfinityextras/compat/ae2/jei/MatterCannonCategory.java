package nadiendev.kjsinfinityextras.compat.ae2.jei;

import appeng.core.definitions.AEItems;
import appeng.recipes.mattercannon.MatterCannonAmmo;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Locale;

final class MatterCannonCategory extends AbstractRecipeCategory<RecipeHolder<MatterCannonAmmo>> {
    private static final int WIDTH = 120;

    MatterCannonCategory(IGuiHelper gui) {
        super(AE2JeiRegistration.MATTER_CANNON,
                Component.translatableWithFallback("kjsinfinityextras.jei.ae2.matter_cannon_ammo", "Matter Cannon Ammo"),
                gui.createDrawableItemLike(AEItems.MATTER_CANNON),
                WIDTH, 20);
    }

    static boolean isValid(MatterCannonAmmo recipe) {
        return !recipe.getAmmo().isEmpty();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MatterCannonAmmo> holder, IFocusGroup focuses) {
        builder.addInputSlot(2, 2)
                .setStandardSlotBackground()
                .addIngredients(holder.value().getAmmo());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<MatterCannonAmmo> holder, IFocusGroup focuses) {
        String weight = String.format(Locale.ROOT, "%.1f", holder.value().getWeight());
        AE2JeiUtil.label(builder, Component.translatableWithFallback("kjsinfinityextras.jei.ae2.matter_cannon_ammo.weight", "Weight: %s", weight),
                24, 6, WIDTH - 24)
                .setTextAlignment(HorizontalAlignment.LEFT);
    }
}
