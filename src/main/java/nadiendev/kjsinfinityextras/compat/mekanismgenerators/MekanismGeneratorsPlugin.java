package nadiendev.kjsinfinityextras.compat.mekanismgenerators;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import nadiendev.kjsinfinityextras.compat.OwnedRecipeNamespace;
import nadiendev.kjsinfinityextras.compat.mekanismcommon.MekanismChemicalComponents;

public class MekanismGeneratorsPlugin implements KubeJSPlugin {
    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        MekanismChemicalComponents.register(registry);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        OwnedRecipeNamespace.install(registry, "mekanismgenerators")
            .own("fission", MekanismGeneratorsSchemas.FISSION)
            .own("fusion", MekanismGeneratorsSchemas.FUSION);
    }
}
