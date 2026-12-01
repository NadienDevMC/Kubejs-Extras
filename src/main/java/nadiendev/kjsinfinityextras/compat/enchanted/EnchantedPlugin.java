package nadiendev.kjsinfinityextras.compat.enchanted;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

public class EnchantedPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "enchanted";

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(EnchantedEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String category : EnchantedRegistryKubeEvent.CATEGORIES) {
            try {
                EnchantedEvents.REGISTRY.post(ScriptType.STARTUP, category, new EnchantedRegistryKubeEvent(category));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run EnchantedEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.BLOCK, reg -> reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "chalk"), ChalkBlockBuilder.class, ChalkBlockBuilder::new));
        registry.of(Registries.ITEM, reg -> {
            reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "poppet"), PoppetItemBuilder.class, PoppetItemBuilder::new);
            reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "brew"), BrewItemBuilder.class, BrewItemBuilder::new);
        });
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        for (RiteBuilder rite : RiteBuilder.ALL) {
            try {
                generator.json(rite.dataPath(), rite.toJson());
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate Enchanted rite '{}'", rite.id, ex);
            }
        }
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        for (RiteBuilder rite : RiteBuilder.ALL) {
            try {
                rite.generateLang(event);
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate lang for Enchanted rite '{}'", rite.id, ex);
            }
        }
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace namespace = registry.namespace(MOD_ID);
        namespace.register("byproduct", EnchantedSchemas.BYPRODUCT);
        namespace.register("distilling", EnchantedSchemas.DISTILLING);
        namespace.register("kettle", EnchantedSchemas.KETTLE);
        namespace.register("witch_cauldron", EnchantedSchemas.WITCH_CAULDRON);
        namespace.register("wheel", EnchantedSchemas.WHEEL);
        namespace.register("spinning", EnchantedSchemas.SPINNING);
    }
}
