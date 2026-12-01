package nadiendev.kjsinfinityextras.compat.ae2.jei;

import appeng.core.definitions.AEBlocks;
import appeng.recipes.handlers.ChargerRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

final class ChargerCategory extends AbstractRecipeCategory<RecipeHolder<ChargerRecipe>> {
    private static final int CRANK_TURNS = 10;
    private static final int POWER_AE = 1600;

    ChargerCategory(IGuiHelper gui) {
        super(AE2JeiRegistration.CHARGER,
                Component.translatable("ae2.emi_integration.category_charger"),
                gui.createDrawableItemLike(AEBlocks.CHARGER),
                110, 44);
    }

    static boolean isValid(ChargerRecipe recipe) {
        return !recipe.getResultItem().isEmpty() && !recipe.getIngredient().isEmpty();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ChargerRecipe> holder, IFocusGroup focuses) {
        ChargerRecipe recipe = holder.value();
        builder.addInputSlot(31, 6)
                .setStandardSlotBackground()
                .addIngredients(recipe.getIngredient());
        builder.addOutputSlot(85, 6)
                .setOutputSlotBackground()
                .addItemStack(recipe.getResultItem());
        builder.addSlot(RecipeIngredientRole.CATALYST, 2, 26)
                .addItemLike(AEBlocks.CRANK);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<ChargerRecipe> holder, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(55, 6);
        AE2JeiUtil.label(builder, Component.translatable("ae2.rei_jei_integration.charger_required_power", CRANK_TURNS, POWER_AE),
                20, 31, 90);
    }
}
