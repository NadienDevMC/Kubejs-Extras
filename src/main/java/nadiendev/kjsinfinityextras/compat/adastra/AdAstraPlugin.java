package nadiendev.kjsinfinityextras.compat.adastra;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public class AdAstraPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "ad_astra";

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(AdAstraEvents.GROUP);
    }

    @Override
    public void initStartup() {
        AdAstraRegistryKubeEvent.planets().clear();

        for (String category : AdAstraRegistryKubeEvent.CATEGORIES) {
            try {
                if (AdAstraEvents.REGISTRY.hasListeners(category)) {
                    AdAstraEvents.REGISTRY.post(ScriptType.STARTUP, category, new AdAstraRegistryKubeEvent(category));
                }
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run AdAstraEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        for (Map.Entry<ResourceLocation, PlanetBuilder> entry : AdAstraRegistryKubeEvent.planets().entrySet()) {
            try {
                generator.json(entry.getKey().withPrefix(AdAstraRegistryKubeEvent.PLANETS + "/"), entry.getValue().toJson());
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate Ad Astra planet '{}'", entry.getKey(), ex);
            }
        }
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        for (PlanetBuilder builder : AdAstraRegistryKubeEvent.planets().values()) {
            try {
                builder.generateLang(event);
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate lang for Ad Astra planet '{}'", builder.id, ex);
            }
        }
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace ns = registry.namespace(MOD_ID);
        ns.register("compressing", AdAstraSchemas.COMPRESSING);
        ns.register("alloying", AdAstraSchemas.ALLOYING);
        ns.register("cryo_freezing", AdAstraSchemas.CRYO_FREEZING);
        ns.register("refining", AdAstraSchemas.FLUID_TO_FLUID);
        ns.register("oxygen_loading", AdAstraSchemas.FLUID_TO_FLUID);
        ns.register("nasa_workbench", AdAstraSchemas.NASA_WORKBENCH);
        ns.register("space_station_recipe", AdAstraSchemas.SPACE_STATION);
    }
}
