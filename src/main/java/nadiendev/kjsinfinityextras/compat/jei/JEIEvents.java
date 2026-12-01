package nadiendev.kjsinfinityextras.compat.jei;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiCatalystsKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiCategoriesKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiDenyCategoriesKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiDenyRecipesKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiGuiHandlersKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiRecipesKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiRegistrationKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiRuntimeKubeEvent;
import nadiendev.kjsinfinityextras.compat.jei.event.JeiTransferKubeEvent;

public interface JEIEvents {
    EventGroup GROUP = EventGroup.of("JEIEvents");

    EventHandler DENY_CATEGORIES = GROUP.client("denyCategories", () -> JeiDenyCategoriesKubeEvent.class);
    EventHandler DENY_RECIPES = GROUP.client("denyRecipes", () -> JeiDenyRecipesKubeEvent.class);

    EventHandler CONFIGURE = GROUP.client("configure", () -> JeiRegistrationKubeEvent.Configure.class);
    EventHandler REGISTER_ITEM_SUBTYPES = GROUP.client("registerItemSubtypes", () -> JeiRegistrationKubeEvent.ItemSubtypes.class);
    EventHandler REGISTER_FLUID_SUBTYPES = GROUP.client("registerFluidSubtypes", () -> JeiRegistrationKubeEvent.FluidSubtypes.class);
    EventHandler REGISTER_INGREDIENTS = GROUP.client("registerIngredients", () -> JeiRegistrationKubeEvent.Ingredients.class);
    EventHandler REGISTER_EXTRA_INGREDIENTS = GROUP.client("registerExtraIngredients", () -> JeiRegistrationKubeEvent.ExtraIngredients.class);
    EventHandler REGISTER_INGREDIENT_ALIASES = GROUP.client("registerIngredientAliases", () -> JeiRegistrationKubeEvent.IngredientAliases.class);
    EventHandler REGISTER_ADVANCED_SEARCH = GROUP.client("registerAdvancedSearch", () -> JeiRegistrationKubeEvent.AdvancedSearch.class);
    EventHandler REGISTER_MOD_INFO = GROUP.client("registerModInfo", () -> JeiRegistrationKubeEvent.ModInfo.class);
    EventHandler REGISTER_CATEGORIES = GROUP.client("registerCategories", () -> JeiCategoriesKubeEvent.class);
    EventHandler REGISTER_VANILLA_CATEGORY_EXTENSIONS = GROUP.client("registerVanillaCategoryExtensions", () -> JeiRegistrationKubeEvent.VanillaCategoryExtensions.class);
    EventHandler REGISTER_RECIPES = GROUP.client("registerRecipes", () -> JeiRecipesKubeEvent.class);
    EventHandler REGISTER_TRANSFER_HANDLERS = GROUP.client("registerTransferHandlers", () -> JeiTransferKubeEvent.class);
    EventHandler REGISTER_CATALYSTS = GROUP.client("registerCatalysts", () -> JeiCatalystsKubeEvent.class);
    EventHandler REGISTER_GUI_HANDLERS = GROUP.client("registerGuiHandlers", () -> JeiGuiHandlersKubeEvent.class);
    EventHandler REGISTER_ADVANCED = GROUP.client("registerAdvanced", () -> JeiRegistrationKubeEvent.Advanced.class);
    EventHandler REGISTER_RUNTIME = GROUP.client("registerRuntime", () -> JeiRegistrationKubeEvent.Runtime.class);
    EventHandler RUNTIME_AVAILABLE = GROUP.client("runtimeAvailable", () -> JeiRuntimeKubeEvent.class);
    EventHandler RUNTIME_UNAVAILABLE = GROUP.client("runtimeUnavailable", () -> JeiRegistrationKubeEvent.RuntimeUnavailable.class);
}
