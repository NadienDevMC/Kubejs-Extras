package nadiendev.kjsinfinityextras.compat.ae2.jei;

import appeng.core.definitions.AEBlocks;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

final class InscriberCategory extends AbstractRecipeCategory<RecipeHolder<InscriberRecipe>> {
    private static final int ARROW_X = 46;
    private static final int ARROW_Y = 21;

    InscriberCategory(IGuiHelper gui) {
        super(AE2JeiRegistration.INSCRIBER,
                Component.translatable("ae2.emi_integration.category_inscriber"),
                gui.createDrawableItemLike(AEBlocks.INSCRIBER),
                100, 58);
    }

    static boolean isValid(InscriberRecipe recipe) {
        return !recipe.getResultItem().isEmpty() && !recipe.getMiddleInput().isEmpty();
    }

    private static boolean pressMode(InscriberRecipe recipe) {
        return recipe.getProcessType() == InscriberProcessType.PRESS;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<InscriberRecipe> holder, IFocusGroup focuses) {
        InscriberRecipe recipe = holder.value();
        boolean press = pressMode(recipe);

        press(builder.addInputSlot(1, 1), recipe.getTopOptional(), press);
        builder.addInputSlot(21, 21)
                .setStandardSlotBackground()
                .addIngredients(recipe.getMiddleInput());
        press(builder.addInputSlot(1, 41), recipe.getBottomOptional(), press);

        builder.addOutputSlot(78, 21)
                .setOutputSlotBackground()
                .addItemStack(recipe.getResultItem());
    }

    private static void press(IRecipeSlotBuilder slot, Ingredient ingredient, boolean consumed) {
        slot.setStandardSlotBackground().addIngredients(ingredient);
        if (ingredient.isEmpty()) {
            return;
        }

        Component line = consumed
                ? Component.translatable("ae2.rei_jei_integration.consumed").withStyle(ChatFormatting.RED)
                : Component.translatableWithFallback("kjsinfinityextras.jei.ae2.inscriber.not_consumed", "Not consumed").withStyle(ChatFormatting.GREEN);
        slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(line));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<InscriberRecipe> holder, IFocusGroup focuses) {
        boolean press = pressMode(holder.value());
        Component mode = press
                ? Component.translatableWithFallback("kjsinfinityextras.jei.ae2.inscriber.press", "Press")
                : Component.translatableWithFallback("kjsinfinityextras.jei.ae2.inscriber.inscribe", "Inscribe");
        Component detail = press
                ? Component.translatableWithFallback("kjsinfinityextras.jei.ae2.inscriber.press.desc", "The top and bottom items are consumed")
                : Component.translatableWithFallback("kjsinfinityextras.jei.ae2.inscriber.inscribe.desc", "The top and bottom presses are kept");
        builder.addRecipeArrowWidget().setPosition(ARROW_X, ARROW_Y).setTooltip(List.of(
                Component.translatableWithFallback("kjsinfinityextras.jei.ae2.inscriber.mode", "Mode: %s", mode).withStyle(ChatFormatting.GOLD),
                detail.copy().withStyle(ChatFormatting.GRAY)));
    }
}
