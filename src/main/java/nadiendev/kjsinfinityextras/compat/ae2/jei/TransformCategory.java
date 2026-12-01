package nadiendev.kjsinfinityextras.compat.ae2.jei;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.recipes.transform.TransformCircumstance;
import appeng.recipes.transform.TransformRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;

import java.util.List;

final class TransformCategory extends AbstractRecipeCategory<RecipeHolder<TransformRecipe>> {
    private static final int ROWS = 3;
    private static final int INPUTS_RIGHT = 54;
    private static final int TOP = 12;

    private static final int MID = TOP + (ROWS * 18 - 18) / 2;
    private static final int CIRCUMSTANCE_X = 86;

    TransformCategory(IGuiHelper gui) {
        super(AE2JeiRegistration.TRANSFORM,
                Component.translatable("ae2.rei_jei_integration.transform_category"),
                gui.createDrawableItemLike(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED),
                162, TOP + ROWS * 18);
    }

    static boolean isValid(TransformRecipe recipe) {
        return !recipe.getResultItem().isEmpty() && !recipe.getIngredients().isEmpty() && recipe.getCircumstance() != null;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<TransformRecipe> holder, IFocusGroup focuses) {
        TransformRecipe recipe = holder.value();

        List<Ingredient> inputs = recipe.getIngredients();
        int count = inputs.size();
        int rows = Math.min(count, ROWS);
        int cols = (count + ROWS - 1) / ROWS;
        int startX = INPUTS_RIGHT - cols * 18;
        int startY = TOP + (ROWS * 18 - rows * 18) / 2;
        for (int i = 0; i < count; i++) {
            int col = i / ROWS;
            int row = i % ROWS;
            builder.addInputSlot(startX + col * 18 + 1, startY + row * 18 + 1)
                    .setStandardSlotBackground()
                    .addIngredients(inputs.get(i));
        }

        TransformCircumstance circumstance = recipe.getCircumstance();
        IRecipeSlotBuilder catalyst = builder.addSlot(RecipeIngredientRole.CATALYST, CIRCUMSTANCE_X + 1, MID + 1)
                .setStandardSlotBackground();
        if (circumstance.isExplosion()) {
            catalyst.addItemLike(Blocks.TNT);
            catalyst.addItemLike(AEBlocks.TINY_TNT);
        } else if (circumstance.isFluid()) {
            for (Fluid fluid : circumstance.getFluidsForRendering()) {
                Fluid source = AE2JeiUtil.sourceFluid(fluid);
                if (source != null) {
                    catalyst.addFluidStack(source, AE2JeiUtil.FLUID_AMOUNT);
                }
            }
        }

        builder.addOutputSlot(141, MID + 1)
                .setOutputSlotBackground()
                .addItemStack(recipe.getResultItem());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<TransformRecipe> holder, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(INPUTS_RIGHT + 4, MID + 1);
        builder.addRecipeArrowWidget().setPosition(CIRCUMSTANCE_X + 22, MID + 1);

        Component label = holder.value().getCircumstance().isExplosion()
                ? Component.translatable("ae2.rei_jei_integration.explosion")
                : Component.translatable("ae2.rei_jei_integration.submerge_in");
        AE2JeiUtil.label(builder, label, CIRCUMSTANCE_X + 9 - 40, MID - 11, 80);
    }
}
