package nadiendev.kjsinfinityextras.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.gui.handlers.IGlobalGuiHandler;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.gui.handlers.IScreenHandler;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.advanced.IRecipeManagerPluginHelper;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryDecorator;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.recipe.transfer.IRecipeTransferListener;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IAdvancedSearchRegistration;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IIngredientAliasRegistration;
import mezz.jei.api.registration.IModInfoRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.IRuntimeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IIngredientVisibility;
import mezz.jei.api.runtime.IJeiFeatures;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.runtime.config.IJeiConfigManager;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public final class FilteringModPlugin implements IModPlugin {
    private final IModPlugin delegate;

    public FilteringModPlugin(IModPlugin delegate) {
        this.delegate = delegate;
    }

    public IModPlugin getDelegate() {
        return delegate;
    }

    @Override
    public ResourceLocation getPluginUid() {
        return delegate.getPluginUid();
    }

    @Override
    public void configureJei(IJeiFeatures jeiFeatures) {
        delegate.configureJei(jeiFeatures);
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        delegate.registerItemSubtypes(registration);
    }

    @Override
    public <T> void registerFluidSubtypes(ISubtypeRegistration registration, IPlatformFluidHelper<T> platformFluidHelper) {
        delegate.registerFluidSubtypes(registration, platformFluidHelper);
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        delegate.registerIngredients(registration);
    }

    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
        delegate.registerExtraIngredients(registration);
    }

    @Override
    public void registerIngredientAliases(IIngredientAliasRegistration registration) {
        delegate.registerIngredientAliases(registration);
    }

    @Override
    public void registerAdvancedSearch(IAdvancedSearchRegistration registration) {
        delegate.registerAdvancedSearch(registration);
    }

    @Override
    public void registerModInfo(IModInfoRegistration modAliasRegistration) {
        delegate.registerModInfo(modAliasRegistration);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        delegate.registerCategories(new Categories(registration));
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        delegate.registerVanillaCategoryExtensions(registration);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        delegate.registerRecipes(new Recipes(registration));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        delegate.registerRecipeTransferHandlers(new Transfers(registration));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        delegate.registerRecipeCatalysts(new Catalysts(registration));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        delegate.registerGuiHandlers(new GuiHandlers(registration));
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        delegate.registerAdvanced(new Advanced(registration));
    }

    @Override
    public void registerRuntime(IRuntimeRegistration registration) {
        delegate.registerRuntime(registration);
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        delegate.onRuntimeAvailable(jeiRuntime);
    }

    @Override
    public void onRuntimeUnavailable() {
        delegate.onRuntimeUnavailable();
    }

    @Override
    public void onConfigManagerAvailable(IJeiConfigManager configManager) {
        delegate.onConfigManagerAvailable(configManager);
    }

    @Override
    public String toString() {
        return "FilteringModPlugin[" + delegate + "]";
    }

    private static boolean denied(RecipeType<?> type) {
        return JeiState.filter().isCategoryDenied(type);
    }

    private static RecipeType<?>[] allowed(RecipeType<?>[] types) {
        if (types.length == 0) {
            return types;
        }

        List<RecipeType<?>> kept = new ArrayList<>(types.length);

        for (RecipeType<?> type : types) {
            if (!denied(type)) {
                kept.add(type);
            }
        }

        return kept.size() == types.length ? types : kept.toArray(RecipeType<?>[]::new);
    }

    public static final class Categories implements IRecipeCategoryRegistration {
        private final IRecipeCategoryRegistration delegate;

        public Categories(IRecipeCategoryRegistration delegate) {
            this.delegate = delegate;
        }

        @Override
        public IJeiHelpers getJeiHelpers() {
            return delegate.getJeiHelpers();
        }

        @Override
        public void addRecipeCategories(IRecipeCategory<?>... recipeCategories) {
            List<IRecipeCategory<?>> kept = new ArrayList<>(recipeCategories.length);

            for (IRecipeCategory<?> category : recipeCategories) {
                if (category == null) {
                    kept.add(null);
                } else if (denied(category.getRecipeType())) {
                    JeiState.filter().countDeniedCategory();
                } else {
                    kept.add(category);
                    JeiState.addCategory(category);
                }
            }

            if (!kept.isEmpty()) {
                delegate.addRecipeCategories(kept.toArray(IRecipeCategory<?>[]::new));
            }
        }
    }

    public static final class Recipes implements IRecipeRegistration {
        private final IRecipeRegistration delegate;

        public Recipes(IRecipeRegistration delegate) {
            this.delegate = delegate;
        }

        @Override
        public IJeiHelpers getJeiHelpers() {
            return delegate.getJeiHelpers();
        }

        @Override
        public IIngredientManager getIngredientManager() {
            return delegate.getIngredientManager();
        }

        @Override
        public IVanillaRecipeFactory getVanillaRecipeFactory() {
            return delegate.getVanillaRecipeFactory();
        }

        @Override
        public IIngredientVisibility getIngredientVisibility() {
            return delegate.getIngredientVisibility();
        }

        @Override
        public <T> void addRecipes(RecipeType<T> recipeType, List<T> recipes) {
            JeiDenyFilter filter = JeiState.filter();

            if (filter.isCategoryDenied(recipeType)) {
                return;
            }

            List<T> kept = filter.filterRecipes(recipeType, recipes, JeiState.category(recipeType));

            if (!kept.isEmpty()) {
                delegate.addRecipes(recipeType, kept);
            }
        }

        @Override
        public <T> void addIngredientInfo(T ingredient, IIngredientType<T> ingredientType, Component... descriptionComponents) {
            delegate.addIngredientInfo(ingredient, ingredientType, descriptionComponents);
        }

        @Override
        public <T> void addIngredientInfo(List<T> ingredients, IIngredientType<T> ingredientType, Component... descriptionComponents) {
            delegate.addIngredientInfo(ingredients, ingredientType, descriptionComponents);
        }

        @Override
        public void addIngredientInfo(ItemLike ingredient, Component... descriptionComponents) {
            delegate.addIngredientInfo(ingredient, descriptionComponents);
        }

        @Override
        public void addItemStackInfo(ItemStack ingredient, Component... descriptionComponents) {
            delegate.addItemStackInfo(ingredient, descriptionComponents);
        }

        @Override
        public void addItemStackInfo(List<ItemStack> ingredients, Component... descriptionComponents) {
            delegate.addItemStackInfo(ingredients, descriptionComponents);
        }
    }

    public static final class Catalysts implements IRecipeCatalystRegistration {
        private final IRecipeCatalystRegistration delegate;

        public Catalysts(IRecipeCatalystRegistration delegate) {
            this.delegate = delegate;
        }

        @Override
        public IIngredientManager getIngredientManager() {
            return delegate.getIngredientManager();
        }

        @Override
        public IJeiHelpers getJeiHelpers() {
            return delegate.getJeiHelpers();
        }

        @Override
        public void addRecipeCatalysts(RecipeType<?> recipeType, ItemLike... ingredients) {
            if (!denied(recipeType)) {
                delegate.addRecipeCatalysts(recipeType, ingredients);
            }
        }

        @Override
        public void addRecipeCatalysts(RecipeType<?> recipeType, ItemStack... ingredients) {
            if (!denied(recipeType)) {
                delegate.addRecipeCatalysts(recipeType, ingredients);
            }
        }

        @Override
        public void addRecipeCatalyst(RecipeType<?> recipeType, Consumer<IIngredientAcceptor<?>> ingredientAcceptor) {
            if (!denied(recipeType)) {
                delegate.addRecipeCatalyst(recipeType, ingredientAcceptor);
            }
        }

        @Override
        public <T> void addRecipeCatalysts(RecipeType<?> recipeType, IIngredientType<T> ingredientType, List<T> ingredients) {
            if (!denied(recipeType)) {
                delegate.addRecipeCatalysts(recipeType, ingredientType, ingredients);
            }
        }

        @Override
        public void addRecipeCatalyst(ItemLike ingredient, RecipeType<?>... recipeTypes) {
            RecipeType<?>[] kept = allowed(recipeTypes);

            if (kept.length > 0) {
                delegate.addRecipeCatalyst(ingredient, kept);
            }
        }

        @Override
        public void addRecipeCatalyst(ItemStack ingredient, RecipeType<?>... recipeTypes) {
            RecipeType<?>[] kept = allowed(recipeTypes);

            if (kept.length > 0) {
                delegate.addRecipeCatalyst(ingredient, kept);
            }
        }

        @Override
        public <T> void addRecipeCatalyst(IIngredientType<T> ingredientType, T ingredient, RecipeType<?>... recipeTypes) {
            RecipeType<?>[] kept = allowed(recipeTypes);

            if (kept.length > 0) {
                delegate.addRecipeCatalyst(ingredientType, ingredient, kept);
            }
        }
    }

    public static final class Transfers implements IRecipeTransferRegistration {
        private final IRecipeTransferRegistration delegate;

        public Transfers(IRecipeTransferRegistration delegate) {
            this.delegate = delegate;
        }

        @Override
        public IJeiHelpers getJeiHelpers() {
            return delegate.getJeiHelpers();
        }

        @Override
        public IRecipeTransferHandlerHelper getTransferHelper() {
            return delegate.getTransferHelper();
        }

        @Override
        public <C extends AbstractContainerMenu, R> void addRecipeTransferHandler(Class<? extends C> containerClass, MenuType<C> menuType, RecipeType<R> recipeType, int recipeSlotStart, int recipeSlotCount, int inventorySlotStart, int inventorySlotCount) {
            if (!denied(recipeType)) {
                delegate.addRecipeTransferHandler(containerClass, menuType, recipeType, recipeSlotStart, recipeSlotCount, inventorySlotStart, inventorySlotCount);
            }
        }

        @Override
        public <C extends AbstractContainerMenu, R> void addRecipeTransferHandler(IRecipeTransferInfo<C, R> recipeTransferInfo) {
            if (!denied(recipeTransferInfo.getRecipeType())) {
                delegate.addRecipeTransferHandler(recipeTransferInfo);
            }
        }

        @Override
        public <C extends AbstractContainerMenu, R> void addRecipeTransferHandler(IRecipeTransferHandler<C, R> recipeTransferHandler, RecipeType<R> recipeType) {
            if (!denied(recipeType)) {
                delegate.addRecipeTransferHandler(recipeTransferHandler, recipeType);
            }
        }

        @Override
        public <C extends AbstractContainerMenu> void addUniversalRecipeTransferHandler(IUniversalRecipeTransferHandler<C> handler) {
            delegate.addUniversalRecipeTransferHandler(handler);
        }

        @Override
        public <C extends AbstractContainerMenu, R> void addUniversalRecipeTransferHandler(IRecipeTransferHandler<C, R> handler) {
            delegate.addUniversalRecipeTransferHandler(handler);
        }

        @Override
        public void addRecipeTransferListener(IRecipeTransferListener listener) {
            delegate.addRecipeTransferListener(listener);
        }
    }

    public static final class GuiHandlers implements IGuiHandlerRegistration {
        private final IGuiHandlerRegistration delegate;

        public GuiHandlers(IGuiHandlerRegistration delegate) {
            this.delegate = delegate;
        }

        @Override
        public IJeiHelpers getJeiHelpers() {
            return delegate.getJeiHelpers();
        }

        @Override
        public <T extends AbstractContainerScreen<?>> void addGuiContainerHandler(Class<? extends T> guiClass, IGuiContainerHandler<T> guiHandler) {
            delegate.addGuiContainerHandler(guiClass, guiHandler);
        }

        @Override
        public <T extends AbstractContainerScreen<?>> void addGenericGuiContainerHandler(Class<? extends T> guiClass, IGuiContainerHandler<?> guiHandler) {
            delegate.addGenericGuiContainerHandler(guiClass, guiHandler);
        }

        @Override
        public <T extends Screen> void addGuiScreenHandler(Class<T> guiClass, IScreenHandler<T> handler) {
            delegate.addGuiScreenHandler(guiClass, handler);
        }

        @Override
        public void addGlobalGuiHandler(IGlobalGuiHandler globalGuiHandler) {
            delegate.addGlobalGuiHandler(globalGuiHandler);
        }

        @Override
        public <T extends AbstractContainerScreen<?>> void addRecipeClickArea(Class<? extends T> guiContainerClass, int xPos, int yPos, int width, int height, RecipeType<?>... recipeTypes) {
            RecipeType<?>[] kept = allowed(recipeTypes);

            if (kept.length > 0) {
                delegate.addRecipeClickArea(guiContainerClass, xPos, yPos, width, height, kept);
            }
        }

        @Override
        public <T extends Screen> void addGhostIngredientHandler(Class<T> guiClass, IGhostIngredientHandler<T> handler) {
            delegate.addGhostIngredientHandler(guiClass, handler);
        }
    }

    public static final class Advanced implements IAdvancedRegistration {
        private final IAdvancedRegistration delegate;

        public Advanced(IAdvancedRegistration delegate) {
            this.delegate = delegate;
        }

        @Override
        public IJeiHelpers getJeiHelpers() {
            return delegate.getJeiHelpers();
        }

        @Override
        public IRecipeManagerPluginHelper getRecipeManagerPluginHelper() {
            return delegate.getRecipeManagerPluginHelper();
        }

        @Override
        public void addRecipeManagerPlugin(IRecipeManagerPlugin recipeManagerPlugin) {
            delegate.addRecipeManagerPlugin(JeiState.filter().isEmpty() ? recipeManagerPlugin : new ManagerPlugin(recipeManagerPlugin));
        }

        @Override
        public <T> void addTypedRecipeManagerPlugin(RecipeType<T> recipeType, ISimpleRecipeManagerPlugin<T> recipeManagerPlugin) {
            if (!denied(recipeType)) {
                delegate.addTypedRecipeManagerPlugin(recipeType, JeiState.filter().isEmpty() ? recipeManagerPlugin : new SimpleManagerPlugin<>(recipeType, recipeManagerPlugin));
            }
        }

        @Override
        public <T> void addRecipeCategoryDecorator(RecipeType<T> recipeType, IRecipeCategoryDecorator<T> decorator) {
            if (!denied(recipeType)) {
                delegate.addRecipeCategoryDecorator(recipeType, decorator);
            }
        }

        @Override
        public void addRecipeButtonFactory(IRecipeButtonControllerFactory buttonControllerFactory) {
            delegate.addRecipeButtonFactory(buttonControllerFactory);
        }

        @Override
        public IJeiFeatures getJeiFeatures() {
            return delegate.getJeiFeatures();
        }
    }

    private record ManagerPlugin(IRecipeManagerPlugin delegate) implements IRecipeManagerPlugin {
        @Override
        public <V> List<RecipeType<?>> getRecipeTypes(IFocus<V> focus) {
            List<RecipeType<?>> types = delegate.getRecipeTypes(focus);
            return Arrays.asList(allowed(types.toArray(RecipeType<?>[]::new)));
        }

        @Override
        public <T, V> List<T> getRecipes(IRecipeCategory<T> recipeCategory, IFocus<V> focus) {
            return filter(recipeCategory, delegate.getRecipes(recipeCategory, focus));
        }

        @Override
        public <T> List<T> getRecipes(IRecipeCategory<T> recipeCategory) {
            return filter(recipeCategory, delegate.getRecipes(recipeCategory));
        }

        private static <T> List<T> filter(IRecipeCategory<T> category, List<T> recipes) {
            if (denied(category.getRecipeType())) {
                return List.of();
            }

            return JeiState.filter().filterRecipes(category.getRecipeType(), recipes, category);
        }
    }

    private record SimpleManagerPlugin<T>(RecipeType<T> type, ISimpleRecipeManagerPlugin<T> delegate) implements ISimpleRecipeManagerPlugin<T> {
        @Override
        public boolean isHandledInput(ITypedIngredient<?> input) {
            return delegate.isHandledInput(input);
        }

        @Override
        public boolean isHandledOutput(ITypedIngredient<?> output) {
            return delegate.isHandledOutput(output);
        }

        @Override
        public List<T> getRecipesForInput(ITypedIngredient<?> input) {
            return filter(delegate.getRecipesForInput(input));
        }

        @Override
        public List<T> getRecipesForOutput(ITypedIngredient<?> output) {
            return filter(delegate.getRecipesForOutput(output));
        }

        @Override
        public List<T> getAllRecipes() {
            return filter(delegate.getAllRecipes());
        }

        private List<T> filter(List<T> recipes) {
            return JeiState.filter().filterRecipes(type, recipes, JeiState.category(type));
        }
    }
}
