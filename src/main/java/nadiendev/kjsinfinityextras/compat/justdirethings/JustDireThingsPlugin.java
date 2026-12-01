package nadiendev.kjsinfinityextras.compat.justdirethings;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;

public class JustDireThingsPlugin implements KubeJSPlugin {
    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        registry.register(BlockTagInputComponent.TYPE);
        registry.register(ItemIdComponent.TYPE);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace ns = registry.namespace("justdirethings");
        ns.register("goospread", JustDireThingsSchemas.GOOSPREAD);
        ns.register("goospread_tag", JustDireThingsSchemas.GOOSPREAD_TAG);
        ns.register("fluiddrop", JustDireThingsSchemas.FLUIDDROP);
        ns.register("ability", JustDireThingsSchemas.ABILITY);
        ns.register("paxel", JustDireThingsSchemas.PAXEL);
    }
}
