package nadiendev.kjsinfinityextras.compat.jei;

import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.script.ScriptType;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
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
import mezz.jei.api.runtime.IJeiFeatures;
import mezz.jei.api.runtime.IJeiRuntime;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.extendedcrafting.RecipeMakerJei;
import nadiendev.kjsinfinityextras.compat.jei.category.ScriptCategory;
import nadiendev.kjsinfinityextras.compat.jei.category.ScriptCategoryBuilder;
import nadiendev.kjsinfinityextras.compat.jei.category.ScriptRecipe;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiCatalystsKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiCategoriesKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiDenyCategoriesKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiDenyRecipesKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiGuiHandlersKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiRecipesKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiRegistrationKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiRuntimeKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiTransferKubeEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

@mezz.jei.api.JeiPlugin
public class KubeJeiModPlugin implements IModPlugin {
    private static final ResourceLocation UID = KubeJSInfinityExtras.id("jei");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    private static void post(EventHandler handler, KubeEvent event) {
        if (!handler.hasListeners()) {
            return;
        }

        try {
            handler.post(ScriptType.CLIENT, event);
        } catch (Throwable ex) {
            ConsoleJS.CLIENT.error("JEIEvents." + handler.name + " failed: " + ex);
            KubeJSInfinityExtras.LOGGER.error("JEIEvents.{} failed", handler.name, ex);
        }
    }

    @Override
    public void configureJei(IJeiFeatures jeiFeatures) {
        boolean hooked = JeiPluginListHook.install();
        JeiDenyFilter filter = new JeiDenyFilter();
        JeiState.startSession(filter, hooked);
        post(JEIEvents.DENY_CATEGORIES, new JeiDenyCategoriesKubeEvent(filter));
        post(JEIEvents.DENY_RECIPES, new JeiDenyRecipesKubeEvent(filter));
        post(JEIEvents.CONFIGURE, new JeiRegistrationKubeEvent.Configure(jeiFeatures));
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        post(JEIEvents.REGISTER_ITEM_SUBTYPES, new JeiRegistrationKubeEvent.ItemSubtypes(registration));
    }

    @Override
    public <T> void registerFluidSubtypes(ISubtypeRegistration registration, IPlatformFluidHelper<T> platformFluidHelper) {
        post(JEIEvents.REGISTER_FLUID_SUBTYPES, new JeiRegistrationKubeEvent.FluidSubtypes(registration, platformFluidHelper));
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        post(JEIEvents.REGISTER_INGREDIENTS, new JeiRegistrationKubeEvent.Ingredients(registration));
    }

    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
        post(JEIEvents.REGISTER_EXTRA_INGREDIENTS, new JeiRegistrationKubeEvent.ExtraIngredients(registration));
    }

    @Override
    public void registerIngredientAliases(IIngredientAliasRegistration registration) {
        post(JEIEvents.REGISTER_INGREDIENT_ALIASES, new JeiRegistrationKubeEvent.IngredientAliases(registration));
    }

    @Override
    public void registerAdvancedSearch(IAdvancedSearchRegistration registration) {
        post(JEIEvents.REGISTER_ADVANCED_SEARCH, new JeiRegistrationKubeEvent.AdvancedSearch(registration));
    }

    @Override
    public void registerModInfo(IModInfoRegistration modAliasRegistration) {
        post(JEIEvents.REGISTER_MOD_INFO, new JeiRegistrationKubeEvent.ModInfo(modAliasRegistration));
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        JeiState.setHelpers(registration.getJeiHelpers());
        IRecipeCategoryRegistration filtered = JeiState.isHooked() ? registration : new FilteringModPlugin.Categories(registration);
        JeiCategoriesKubeEvent event = new JeiCategoriesKubeEvent(filtered);
        post(JEIEvents.REGISTER_CATEGORIES, event);

        for (ScriptCategoryBuilder builder : event.getBuilders()) {
            try {
                ScriptCategory category = builder.build();

                if (JeiState.filter().isCategoryDenied(category.getRecipeType())) {
                    continue;
                }

                if (JeiState.scriptCategory(category.getRecipeType().getUid()) != null) {
                    ConsoleJS.CLIENT.error("JEIEvents.registerCategories: category '" + category.getRecipeType().getUid() + "' is created twice, the second one is ignored");
                    continue;
                }

                filtered.addRecipeCategories(category);
                JeiState.addScriptCategory(category);
                JeiState.addCategory(category);
            } catch (Throwable ex) {
                ConsoleJS.CLIENT.error("JEIEvents.registerCategories: could not build a script category: " + ex);
            }
        }
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        post(JEIEvents.REGISTER_VANILLA_CATEGORY_EXTENSIONS, new JeiRegistrationKubeEvent.VanillaCategoryExtensions(registration));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        JeiState.setHelpers(registration.getJeiHelpers());
        IRecipeRegistration filtered = JeiState.isHooked() ? registration : new FilteringModPlugin.Recipes(registration);

        for (ScriptCategory category : JeiState.scriptCategories()) {
            try {
                List<ScriptRecipe> recipes = category.collectRecipes();

                if (!recipes.isEmpty()) {
                    filtered.addRecipes(category.getRecipeType(), recipes);
                }
            } catch (Throwable ex) {
                ConsoleJS.CLIENT.error("JEI category '" + category.getRecipeType().getUid() + "': could not add its recipes: " + ex);
            }
        }

        JeiRecipesKubeEvent event = new JeiRecipesKubeEvent(filtered);
        post(JEIEvents.REGISTER_RECIPES, event);

        try {
            event.flush();
        } catch (Throwable ex) {
            ConsoleJS.CLIENT.error("JEIEvents.registerRecipes: could not add the script recipes: " + ex);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        IRecipeCatalystRegistration filtered = JeiState.isHooked() ? registration : new FilteringModPlugin.Catalysts(registration);

        for (ScriptCategory category : JeiState.scriptCategories()) {
            for (ItemStack stack : category.getCatalysts()) {
                filtered.addRecipeCatalyst(stack, category.getRecipeType());
            }
        }

        post(JEIEvents.REGISTER_CATALYSTS, new JeiCatalystsKubeEvent(filtered));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        IRecipeTransferRegistration filtered = JeiState.isHooked() ? registration : new FilteringModPlugin.Transfers(registration);
        post(JEIEvents.REGISTER_TRANSFER_HANDLERS, new JeiTransferKubeEvent(filtered));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        IGuiHandlerRegistration filtered = JeiState.isHooked() ? registration : new FilteringModPlugin.GuiHandlers(registration);
        post(JEIEvents.REGISTER_GUI_HANDLERS, new JeiGuiHandlersKubeEvent(filtered));

        if (ModList.get().isLoaded("extendedcrafting")) {
            try {
                RecipeMakerJei.register(registration);
            } catch (Throwable ex) {
                KubeJSInfinityExtras.LOGGER.error("KubeJS Infinity Extras: could not register the recipe maker's JEI drag-and-drop", ex);
            }
        }
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        IAdvancedRegistration filtered = JeiState.isHooked() ? registration : new FilteringModPlugin.Advanced(registration);
        post(JEIEvents.REGISTER_ADVANCED, new JeiRegistrationKubeEvent.Advanced(filtered));
    }

    @Override
    public void registerRuntime(IRuntimeRegistration registration) {
        post(JEIEvents.REGISTER_RUNTIME, new JeiRegistrationKubeEvent.Runtime(registration));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        JeiState.setRuntime(jeiRuntime);
        JeiDenyFilter filter = JeiState.filter();

        if (!filter.isEmpty()) {
            if (JeiState.isHooked()) {
                KubeJSInfinityExtras.LOGGER.info("KubeJS Infinity Extras: JEI deny rules removed {} categories and {} recipes before registration", filter.deniedCategories(), filter.deniedRecipes());
            } else {
                hideDenied(jeiRuntime.getRecipeManager(), filter);
            }
        }

        post(JEIEvents.RUNTIME_AVAILABLE, new JeiRuntimeKubeEvent(jeiRuntime));
    }

    @Override
    public void onRuntimeUnavailable() {
        post(JEIEvents.RUNTIME_UNAVAILABLE, new JeiRegistrationKubeEvent.RuntimeUnavailable());
        JeiState.setRuntime(null);
    }

    private static void hideDenied(IRecipeManager manager, JeiDenyFilter filter) {
        int categories = 0;
        int recipes = 0;

        for (IRecipeCategory<?> category : manager.createRecipeCategoryLookup().includeHidden().get().toList()) {
            try {
                if (filter.isCategoryDenied(category.getRecipeType())) {
                    manager.hideRecipeCategory(category.getRecipeType());
                    categories++;
                } else {
                    recipes += hideDeniedRecipes(manager, filter, category);
                }
            } catch (Throwable ex) {
                KubeJSInfinityExtras.LOGGER.warn("KubeJS Infinity Extras: could not apply JEI deny rules to '{}'", category.getRecipeType().getUid(), ex);
            }
        }

        KubeJSInfinityExtras.LOGGER.info("KubeJS Infinity Extras: JEI deny rules hid {} categories and {} recipes after loading (fallback)", categories, recipes);
    }

    private static <T> int hideDeniedRecipes(IRecipeManager manager, JeiDenyFilter filter, IRecipeCategory<T> category) {
        RecipeType<T> type = category.getRecipeType();
        List<T> all = manager.createRecipeLookup(type).includeHidden().get().toList();
        List<T> kept = filter.filterRecipes(type, all, category);

        if (kept.size() == all.size()) {
            return 0;
        }

        Set<T> keptSet = Collections.newSetFromMap(new IdentityHashMap<>());
        keptSet.addAll(kept);
        List<T> denied = all.stream().filter(recipe -> !keptSet.contains(recipe)).toList();
        manager.hideRecipes(type, denied);
        return denied.size();
    }
}
