package nadiendev.kjsinfinityextras.compat.agritechevolved;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import nadiendev.kjsinfinityextras.compat.agritechtwo.AgritechSupport;

public class AgritechEvolvedPlugin implements KubeJSPlugin {
    public static final AgritechSupport SUPPORT = new AgritechSupport("agritechevolved", "AgritechEvolvedEvents");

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
        SUPPORT.registerRecipeSchemas(registry).register("durability_shapeless", AgritechEvolvedSchemas.DURABILITY_SHAPELESS);
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        SUPPORT.generateData(generator);
    }
}
