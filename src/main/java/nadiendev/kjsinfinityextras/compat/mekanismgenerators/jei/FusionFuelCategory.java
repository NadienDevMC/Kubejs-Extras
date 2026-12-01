package nadiendev.kjsinfinityextras.compat.mekanismgenerators.jei;

import mekanism.api.chemical.ChemicalStack;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

final class FusionFuelCategory implements IRecipeCategory<FusionFuelCategory.Display> {
    record Display(ResourceLocation id, ChemicalStack first, ChemicalStack second, ChemicalStack burned, double energy) {
        boolean isPair() {
            return !first.isEmpty() && !second.isEmpty();
        }
    }

    static final RecipeType<Display> TYPE = RecipeType.create(KubeJSInfinityExtras.MOD_ID, "fusion_fuel", Display.class);

    private static final int WIDTH = 160;
    private static final int HEIGHT = 46;

    private final IDrawable icon;

    FusionFuelCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(MekanismReactorsJei.fusionController());
    }

    @Override
    public RecipeType<Display> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.kjsinfinityextras.fusion_fuel");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public ResourceLocation getRegistryName(Display recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Display recipe, IFocusGroup focuses) {
        if (recipe.isPair()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 4, 4).setStandardSlotBackground().addIngredient(MekanismJEI.TYPE_CHEMICAL, recipe.first());
            builder.addSlot(RecipeIngredientRole.INPUT, 24, 4).setStandardSlotBackground().addIngredient(MekanismJEI.TYPE_CHEMICAL, recipe.second());
            builder.addSlot(RecipeIngredientRole.OUTPUT, 70, 4).setOutputSlotBackground().addIngredient(MekanismJEI.TYPE_CHEMICAL, recipe.burned());
        } else {
            builder.addSlot(RecipeIngredientRole.INPUT, 4, 4).setStandardSlotBackground().addIngredient(MekanismJEI.TYPE_CHEMICAL, recipe.burned());
        }
    }

    @Override
    public void draw(Display recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;

        if (recipe.isPair()) {
            guiGraphics.drawString(font, "->", 48, 9, 0xFF404040, false);
        } else {
            guiGraphics.drawString(font, Component.translatable("jei.kjsinfinityextras.fusion_fuel.direct"), 26, 9, 0xFF404040, false);
        }

        guiGraphics.drawString(font, Component.translatable("jei.kjsinfinityextras.fusion_fuel.energy", String.format("%.2f", recipe.energy())), 4, 28, 0xFF404040, false);
    }
}
