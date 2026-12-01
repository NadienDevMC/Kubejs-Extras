package nadiendev.kjsinfinityextras.compat.ae2.jei;

import appeng.core.definitions.AEItems;
import appeng.recipes.entropy.EntropyMode;
import appeng.recipes.entropy.EntropyRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

final class EntropyCategory extends AbstractRecipeCategory<RecipeHolder<EntropyRecipe>> {
    private static final int WIDTH = 140;
    private static final int SLOT_Y = 15;
    private static final int OUTPUT_X = 63;
    private static final int MAX_OUTPUTS = (WIDTH - OUTPUT_X + 1) / 18;

    private static final int POWER_AE = 1600;

    EntropyCategory(IGuiHelper gui) {
        super(AE2JeiRegistration.ENTROPY,
                Component.translatable("ae2.emi_integration.category_entropy_manipulator"),
                gui.createDrawableItemLike(AEItems.ENTROPY_MANIPULATOR),
                WIDTH, 47);
    }

    @Nullable
    private static Block inputBlock(EntropyRecipe recipe) {
        return recipe.getInput().block().map(EntropyRecipe.BlockInput::block).orElse(null);
    }

    @Nullable
    private static Fluid inputFluid(EntropyRecipe recipe) {
        return recipe.getInput().fluid().map(EntropyRecipe.FluidInput::fluid).orElse(null);
    }

    @Nullable
    private static Block outputBlock(EntropyRecipe recipe) {
        Block block = recipe.getOutput().block().map(EntropyRecipe.BlockOutput::block).orElse(null);
        return block == null || block == Blocks.AIR || block.defaultBlockState().isAir() ? null : block;
    }

    @Nullable
    private static Fluid outputFluid(EntropyRecipe recipe) {
        return recipe.getOutput().fluid().map(EntropyRecipe.FluidOutput::fluid).orElse(null);
    }

    static boolean isValid(EntropyRecipe recipe) {
        if (!AE2JeiUtil.hasBlockOrFluid(inputBlock(recipe), inputFluid(recipe))) {
            return false;
        }

        return AE2JeiUtil.hasBlockOrFluid(outputBlock(recipe), outputFluid(recipe))
                || recipe.getOutput().drops().stream().anyMatch(stack -> !stack.isEmpty());
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<EntropyRecipe> holder, IFocusGroup focuses) {
        EntropyRecipe recipe = holder.value();

        AE2JeiUtil.addBlockOrFluid(builder.addInputSlot(11, SLOT_Y).setStandardSlotBackground(),
                inputBlock(recipe), inputFluid(recipe));

        int index = 0;
        Block block = outputBlock(recipe);
        Fluid fluid = outputFluid(recipe);
        if (AE2JeiUtil.hasBlockOrFluid(block, fluid)) {
            AE2JeiUtil.addBlockOrFluid(builder.addOutputSlot(OUTPUT_X + index * 18, SLOT_Y).setStandardSlotBackground(), block, fluid);
            index++;
        }

        for (ItemStack drop : recipe.getOutput().drops()) {
            if (drop.isEmpty()) {
                continue;
            }

            if (index >= MAX_OUTPUTS) {
                KubeJSInfinityExtras.LOGGER.warn("AE2 JEI: entropy recipe {} has more outputs than fit, some are not shown", holder.id());
                break;
            }

            builder.addOutputSlot(OUTPUT_X + index * 18, SLOT_Y)
                    .setStandardSlotBackground()
                    .addItemStack(drop);
            index++;
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<EntropyRecipe> holder, IFocusGroup focuses) {
        boolean heat = holder.value().getMode() == EntropyMode.HEAT;
        Component mode = heat
                ? Component.translatable("ae2.rei_jei_integration.entropy_manipulator_heat", POWER_AE)
                : Component.translatable("ae2.rei_jei_integration.entropy_manipulator_cool", POWER_AE);
        Component click = heat
                ? Component.translatable("ae2.rei_jei_integration.right_click")
                : Component.translatable("ae2.rei_jei_integration.shift_right_click");

        AE2JeiUtil.label(builder, mode, 0, 2, WIDTH);
        builder.addRecipeArrowWidget().setPosition(34, SLOT_Y);
        AE2JeiUtil.label(builder, click, 0, 37, WIDTH);
    }
}
