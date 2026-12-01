package nadiendev.kjsinfinityextras.compat.jei.category;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

public class JeiLayoutContext {
    public final IRecipeLayoutBuilder builder;
    public final ScriptRecipe recipe;
    public final IFocusGroup focuses;

    public JeiLayoutContext(IRecipeLayoutBuilder builder, ScriptRecipe recipe, IFocusGroup focuses) {
        this.builder = builder;
        this.recipe = recipe;
        this.focuses = focuses;
    }

    public IRecipeSlotBuilder input(int x, int y, Ingredient ingredient) {
        return builder.addSlot(RecipeIngredientRole.INPUT, x, y).setStandardSlotBackground().addIngredients(ingredient);
    }

    public IRecipeSlotBuilder output(int x, int y, ItemStack stack) {
        return builder.addSlot(RecipeIngredientRole.OUTPUT, x, y).setOutputSlotBackground().addItemStack(stack);
    }

    public IRecipeSlotBuilder fluid(boolean input, int x, int y, int w, int h, long capacity, FluidStack stack) {
        return builder.addSlot(input ? RecipeIngredientRole.INPUT : RecipeIngredientRole.OUTPUT, x, y)
            .setFluidRenderer(capacity, false, w, h)
            .addIngredient(NeoForgeTypes.FLUID_STACK, stack);
    }

    public IRecipeSlotBuilder catalyst(int x, int y, Ingredient ingredient) {
        return builder.addSlot(RecipeIngredientRole.CATALYST, x, y).setStandardSlotBackground().addIngredients(ingredient);
    }

    public JeiLayoutContext shapeless() {
        builder.setShapeless();
        return this;
    }
}
