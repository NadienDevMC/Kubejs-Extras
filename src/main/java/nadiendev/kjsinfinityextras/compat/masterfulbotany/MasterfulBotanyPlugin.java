package nadiendev.kjsinfinityextras.compat.masterfulbotany;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;

public class MasterfulBotanyPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "masterfulbotany";

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        registry.register(RunePositionComponent.RUNE_POSITION);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace namespace = registry.namespace(MOD_ID);
        namespace.register("infuser", MasterfulBotanySchemas.INFUSER);
        namespace.register("rune_ritual", MasterfulBotanySchemas.RUNE_RITUAL);
    }
}
