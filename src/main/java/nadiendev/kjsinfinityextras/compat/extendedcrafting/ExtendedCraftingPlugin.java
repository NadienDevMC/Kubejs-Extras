package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.OwnedRecipeNamespace;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

public class ExtendedCraftingPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "extendedcrafting";

    @Override
    public void init() {
        SingularityInjector.register();
        KubeRecipeMaker.register();
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(ExtendedCraftingEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String category : ExtendedCraftingRegistryKubeEvent.CATEGORIES) {
            try {
                ExtendedCraftingEvents.REGISTRY.post(ScriptType.STARTUP, category, new ExtendedCraftingRegistryKubeEvent(category));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run ExtendedCraftingEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.ITEM, reg -> {
            reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "catalyst"), EcItemBuilder.Catalyst.class, EcItemBuilder.Catalyst::new);
            reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "component"), EcItemBuilder.Component.class, EcItemBuilder.Component::new);
        });
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        for (SingularityBuilder builder : SingularityBuilder.ALL) {
            try {
                builder.generateLang(event);
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate lang for Extended Crafting singularity '{}'", builder.id, ex);
            }
        }
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        OwnedRecipeNamespace namespace = OwnedRecipeNamespace.install(registry, MOD_ID);
        namespace.own("shaped_table", ExtendedCraftingSchemas.SHAPED_TABLE);
        namespace.own("shapeless_table", ExtendedCraftingSchemas.SHAPELESS_TABLE);
        namespace.own("combination", ExtendedCraftingSchemas.COMBINATION);
        namespace.own("compressor", ExtendedCraftingSchemas.COMPRESSOR);
        namespace.own("shaped_ender_crafter", ExtendedCraftingSchemas.SHAPED_ENDER_CRAFTER);
        namespace.own("shapeless_ender_crafter", ExtendedCraftingSchemas.SHAPELESS_ENDER_CRAFTER);
        namespace.own("shaped_flux_crafter", ExtendedCraftingSchemas.SHAPED_FLUX_CRAFTER);
        namespace.own("shapeless_flux_crafter", ExtendedCraftingSchemas.SHAPELESS_FLUX_CRAFTER);
    }
}
