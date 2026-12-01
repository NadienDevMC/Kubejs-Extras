package nadiendev.kjsinfinityextras.compat.mekanismelements;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import nadiendev.kjsinfinityextras.compat.mekanismcommon.MekanismChemicalComponents;

public class MekanismElementsPlugin implements KubeJSPlugin {
    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        MekanismChemicalComponents.register(registry);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace ns = registry.namespace("mekanismelements");
        ns.register("adsorption", MekanismElementsSchemas.ADSORPTION);
        ns.register("chemical_demolition", MekanismElementsSchemas.CHEMICAL_DEMOLITION);
        ns.register("infinity_ore_reprocessing", MekanismElementsSchemas.INFINITY_ORE_REPROCESSING);
        ns.register("radiation_irradiating", MekanismElementsSchemas.RADIATION_IRRADIATING);
    }
}
