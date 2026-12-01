package nadiendev.kjsinfinityextras.compat.farmingforblockheads;

import com.google.gson.JsonElement;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public class FarmingForBlockheadsPlugin implements KubeJSPlugin {
    private static final String MOD_ID = "farmingforblockheads";

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(FarmingForBlockheadsEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String target : new String[]{MarketRegistryKubeEvent.CATEGORIES, MarketRegistryKubeEvent.PRESETS}) {
            try {
                FarmingForBlockheadsEvents.REGISTRY.post(ScriptType.STARTUP, target, new MarketRegistryKubeEvent(target));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run Farming for Blockheads '{}' startup scripts", target, ex);
            }
        }
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        RegistryOps<JsonElement> ops = generator.getRegistries().json();

        ResourceLocation defaultPreset = ResourceLocation.parse(FarmingForBlockheadsSchemas.DEFAULT_PRESET);
        if (!MarketRegistryKubeEvent.presets().containsKey(defaultPreset)) {
            generator.json(defaultPreset.withPrefix(MarketRegistryKubeEvent.PRESETS + "/"), new MarketPresetBuilder(defaultPreset).toJson(ops));
        }

        for (Map.Entry<ResourceLocation, MarketPresetBuilder> entry : MarketRegistryKubeEvent.presets().entrySet()) {
            try {
                generator.json(entry.getKey().withPrefix(MarketRegistryKubeEvent.PRESETS + "/"), entry.getValue().toJson(ops));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate Farming for Blockheads market preset '{}'", entry.getKey(), ex);
            }
        }

        for (Map.Entry<ResourceLocation, MarketCategoryBuilder> entry : MarketRegistryKubeEvent.categories().entrySet()) {
            try {
                generator.json(entry.getKey().withPrefix(MarketRegistryKubeEvent.CATEGORIES + "/"), entry.getValue().toJson(ops));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate Farming for Blockheads market category '{}'", entry.getKey(), ex);
            }
        }
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        for (MarketCategoryBuilder builder : MarketRegistryKubeEvent.categories().values()) {
            try {
                builder.generateLang(event);
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate lang for Farming for Blockheads market category '{}'", builder.id, ex);
            }
        }
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        registry.register(MarketPaymentComponent.TYPE);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        registry.namespace(MOD_ID).register("market", FarmingForBlockheadsSchemas.MARKET);
    }
}
