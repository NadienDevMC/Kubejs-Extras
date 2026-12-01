package nadiendev.kjsinfinityextras.compat.justdynathings;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;

public class JustDynaThingsPlugin implements KubeJSPlugin {
    private static final JustDynaThingsRegistryKubeEvent.Data DATA = new JustDynaThingsRegistryKubeEvent.Data();

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(JustDynaThingsEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String category : JustDynaThingsRegistryKubeEvent.CATEGORIES) {
            try {
                JustDynaThingsEvents.REGISTRY.post(ScriptType.STARTUP, category, new JustDynaThingsRegistryKubeEvent(category, DATA));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run JustDynaThingsEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        registry.register(BlockOrTagComponent.TYPE);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace ns = registry.namespace("justdynathings");
        ns.register("paradox_mixer", JustDynaThingsSchemas.PARADOX_MIXER);
        ns.register("reforger", JustDynaThingsSchemas.REFORGER);
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        DATA.generate(generator);
    }
}
