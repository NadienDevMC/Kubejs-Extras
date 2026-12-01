package nadiendev.kjsinfinityextras.compat.createaddition;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;

public class CreateAdditionPlugin implements KubeJSPlugin {
    private static final String MOD_ID = "createaddition";

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace namespace = registry.namespace(MOD_ID);
        namespace.register("rolling", CreateAdditionSchemas.ROLLING);
        namespace.register("charging", CreateAdditionSchemas.CHARGING);
        namespace.register("liquid_burning", CreateAdditionSchemas.LIQUID_BURNING);
    }
}
