package nadiendev.kjsinfinityextras.compat.jei.event;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import nadiendev.kjsinfinityextras.compat.jei.JeiState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class JeiRuntimeKubeEvent extends JeiKubeEvent {
    private final IJeiRuntime runtime;

    public JeiRuntimeKubeEvent(IJeiRuntime runtime) {
        this.runtime = runtime;
    }

    public IJeiRuntime getRuntime() {
        return runtime;
    }

    @Override
    @Nullable
    public IJeiHelpers getJeiHelpers() {
        return runtime.getJeiHelpers();
    }

    public IRecipeManager getRecipeManager() {
        return runtime.getRecipeManager();
    }

    @Override
    public IIngredientManager getIngredientManager() {
        return runtime.getIngredientManager();
    }

    public List<ResourceLocation> getCategoryIds() {
        return JeiState.knownCategoryIds();
    }

    public JeiRuntimeKubeEvent hideCategory(String category) {
        RecipeType<?> type = JeiState.recipeTypeOrWarn("JEIEvents.runtimeAvailable", category);

        if (type != null) {
            runtime.getRecipeManager().hideRecipeCategory(type);
        }

        return this;
    }

    public JeiRuntimeKubeEvent showCategory(String category) {
        RecipeType<?> type = JeiState.recipeTypeOrWarn("JEIEvents.runtimeAvailable", category);

        if (type != null) {
            runtime.getRecipeManager().unhideRecipeCategory(type);
        }

        return this;
    }

    public JeiRuntimeKubeEvent showRecipes(ItemStack stack, boolean output) {
        if (stack == null || stack.isEmpty()) {
            ConsoleJS.CLIENT.warn("JEIEvents.runtimeAvailable: showRecipes needs an item");
            return this;
        }

        IFocus<ItemStack> focus = runtime.getJeiHelpers().getFocusFactory().createFocus(output ? RecipeIngredientRole.OUTPUT : RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK, stack);
        runtime.getRecipesGui().show(focus);
        return this;
    }

    public JeiRuntimeKubeEvent showCategories(String... categories) {
        List<RecipeType<?>> types = new ArrayList<>();

        for (String category : categories) {
            RecipeType<?> type = JeiState.recipeTypeOrWarn("JEIEvents.runtimeAvailable", category);

            if (type != null) {
                types.add(type);
            }
        }

        if (!types.isEmpty()) {
            runtime.getRecipesGui().showTypes(types);
        }

        return this;
    }

    public JeiRuntimeKubeEvent setFilterText(String text) {
        runtime.getIngredientFilter().setFilterText(text == null ? "" : text);
        return this;
    }
}
