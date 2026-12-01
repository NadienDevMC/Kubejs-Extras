package nadiendev.kjsinfinityextras.compat.nuclearcraft;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import igentuman.nc.recipe.UniversalProcessorRecipeSerializer;
import igentuman.nc.registration.ModEntry;
import igentuman.nc.setup.ModEntries;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.OwnedRecipeNamespace;
import nadiendev.kjsinfinityextras.compat.nuclearcraft.registry.CoolerBlockBuilder;
import nadiendev.kjsinfinityextras.compat.nuclearcraft.registry.NCCategory;
import nadiendev.kjsinfinityextras.compat.nuclearcraft.registry.NCContent;
import nadiendev.kjsinfinityextras.compat.nuclearcraft.registry.NCEvents;
import nadiendev.kjsinfinityextras.compat.nuclearcraft.registry.NCFluidBuilder;
import nadiendev.kjsinfinityextras.compat.nuclearcraft.registry.NCItemBuilder;
import nadiendev.kjsinfinityextras.compat.nuclearcraft.registry.NCRegistryKubeEvent;
import nadiendev.kjsinfinityextras.compat.nuclearcraft.schema.NCSchemas;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NuclearCraftPlugin implements KubeJSPlugin {
    private static final String NC = "nuclearcraft";

    private static final Map<String, RecipeSchema> EXTRA_SCHEMAS = new LinkedHashMap<>();

    static {
        EXTRA_SCHEMAS.put("fission_reactor", NCSchemas.FISSION_REACTOR);
        EXTRA_SCHEMAS.put("fission_boiling", NCSchemas.FISSION_BOILING);
        EXTRA_SCHEMAS.put("fusion_reactor", NCSchemas.FUSION_REACTOR);
        EXTRA_SCHEMAS.put("fusion_coolant", NCSchemas.FUSION_COOLANT);
        EXTRA_SCHEMAS.put("heat_exchanger", NCSchemas.HEAT_EXCHANGER);
        EXTRA_SCHEMAS.put("turbine", NCSchemas.TURBINE);
        EXTRA_SCHEMAS.put("nuclear_blast", NCSchemas.NUCLEAR_BLAST);
        EXTRA_SCHEMAS.put("target_chamber", NCSchemas.TARGET_CHAMBER);
        EXTRA_SCHEMAS.put("decay_chamber", NCSchemas.DECAY_CHAMBER);
        EXTRA_SCHEMAS.put("collision_chamber", NCSchemas.COLLISION_CHAMBER);
        EXTRA_SCHEMAS.put("accelerator_coolant", NCSchemas.ACCELERATOR_COOLANT);
        EXTRA_SCHEMAS.put("kugelblitz_chamber", NCSchemas.KUGELBLITZ_CHAMBER);
    }

    private static ResourceLocation nc(String path) {
        return ResourceLocation.fromNamespaceAndPath(NC, path);
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(NCEvents.GROUP);
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.ITEM, reg -> {
            reg.add(nc("plate"), NCItemBuilder.Plate.class, NCItemBuilder.Plate::new);
            reg.add(nc("rod"), NCItemBuilder.Rod.class, NCItemBuilder.Rod::new);
            reg.add(nc("gear"), NCItemBuilder.Gear.class, NCItemBuilder.Gear::new);
            reg.add(nc("radioactive"), NCItemBuilder.Radioactive.class, NCItemBuilder.Radioactive::new);
        });
        registry.of(Registries.BLOCK, reg -> reg.add(nc("cooler"), CoolerBlockBuilder.class, CoolerBlockBuilder::new));
        registry.of(Registries.FLUID, reg -> reg.add(nc("fluid"), NCFluidBuilder.class, NCFluidBuilder::new));
    }

    @Override
    public void initStartup() {
        for (NCCategory category : NCCategory.values()) {
            for (String name : category.names) {
                try {
                    NCRegistryKubeEvent event = new NCRegistryKubeEvent(category);
                    NCEvents.REGISTRY.post(ScriptType.STARTUP, name, event);
                    event.finish();
                } catch (Exception ex) {
                    KubeJSInfinityExtras.LOGGER.error("[NuclearCraft] NuclearcraftEvents.registry('{}') failed", name, ex);
                }
            }
        }

        NCContent.refreshHeatSinkSchedule();
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        OwnedRecipeNamespace namespace = OwnedRecipeNamespace.install(registry, NC);

        for (String path : universalProcessorTypes()) {
            namespace.own(path, NCSchemas.UNIVERSAL_PROCESSOR);
        }

        EXTRA_SCHEMAS.forEach(namespace::own);
    }

    private static Iterable<String> universalProcessorTypes() {
        List<String> list = new ArrayList<>();

        for (ModEntry entry : ModEntries.ENTRIES.values()) {
            try {
                if (entry.hasRecipes() && entry.recipeSerializer() != null
                    && entry.recipeSerializer().get() instanceof UniversalProcessorRecipeSerializer) {
                    ResourceLocation id = entry.recipeType().getId();

                    if (id.getNamespace().equals(NC) && !list.contains(id.getPath())) {
                        list.add(id.getPath());
                    }
                }
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.debug("[NuclearCraft] Skipping recipe type of {}", entry.name(), ex);
            }
        }

        return list;
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        NCContent.generateData(generator);
    }

    @Override
    public void generateAssets(KubeAssetGenerator generator) {
        NCContent.generateAssets(generator);
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        NCContent.generateLang(event);
    }
}
