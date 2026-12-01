package nadiendev.kjsinfinityextras.compat.xycraft;

import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import net.neoforged.fml.ModList;

public class XyCraftPlugin implements KubeJSPlugin {
    public static final String MACHINES = "xycraft_machines";

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        XyComponents.register(registry);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        if (ModList.get().isLoaded(MACHINES)) {
            XyMachinesSchemas.register(registry.namespace(MACHINES));
        }
    }
}
