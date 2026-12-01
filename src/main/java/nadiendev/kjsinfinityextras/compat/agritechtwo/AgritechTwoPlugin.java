package nadiendev.kjsinfinityextras.compat.agritechtwo;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;

public class AgritechTwoPlugin implements KubeJSPlugin {
    public static final AgritechSupport SUPPORT = new AgritechSupport("agritechtwo", "AgritechTwoEvents");

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        SUPPORT.registerEvents(registry);
    }

    @Override
    public void initStartup() {
        SUPPORT.initStartup();
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        SUPPORT.registerRecipeComponents(registry);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        SUPPORT.registerRecipeSchemas(registry);
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        SUPPORT.generateData(generator);
    }
}
