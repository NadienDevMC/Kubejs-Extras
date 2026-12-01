package nadiendev.kjsinfinityextras.compat.apotheosis;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.ApothDataBuilder;

public class ApotheosisPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "apotheosis";

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(ApotheosisEvents.GROUP);
    }

    @Override
    public void initStartup() {
        ApotheosisRegistryKubeEvent.ALL.clear();

        for (String category : ApotheosisRegistryKubeEvent.categories()) {
            try {
                ApotheosisEvents.REGISTRY.post(ScriptType.STARTUP, category, new ApotheosisRegistryKubeEvent(category));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run ApotheosisEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        bindings.add("ApotheosisIngredients", ApotheosisIngredients.class);
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        for (ApothDataBuilder builder : ApotheosisRegistryKubeEvent.ALL) {
            try {
                generator.json(builder.dataPath(), builder.toJson());
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate Apotheosis {} entry '{}'", builder.folder(), builder.id, ex);
            }
        }
    }

    @Override
    public void generateAssets(KubeAssetGenerator generator) {
        for (ApothDataBuilder builder : ApotheosisRegistryKubeEvent.ALL) {
            builder.generateAssets(generator);
        }
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        for (ApothDataBuilder builder : ApotheosisRegistryKubeEvent.ALL) {
            builder.generateLang(event);
        }
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        registry.register(SalvageOutputComponent.SALVAGE_OUTPUT);
        registry.register(ApothIngredientComponent.APOTH_INGREDIENT);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace namespace = registry.namespace(MOD_ID);
        namespace.register("salvaging", ApotheosisSchemas.SALVAGING);
        namespace.register("reforging", ApotheosisSchemas.REFORGING);
        namespace.register("purity_upgrade", ApotheosisSchemas.PURITY_UPGRADE);
        namespace.register("basic_gem_cutting", ApotheosisSchemas.BASIC_GEM_CUTTING);
        namespace.register("sized_upgrade_recipe", ApotheosisSchemas.SIZED_UPGRADE);
        namespace.register("add_sockets", ApotheosisSchemas.ADD_SOCKETS);
        namespace.register("potion_charm_crafting", ApotheosisSchemas.POTION_CHARM_CRAFTING);

        for (String special : new String[]{"socketing", "withdrawal", "supremacy", "unnaming", "malice"}) {
            namespace.register(special, ApotheosisSchemas.SPECIAL);
        }
    }
}
