package nadiendev.kjsinfinityextras.compat.hephaestus;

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
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;

import java.util.LinkedHashMap;
import java.util.Map;

public class HephaestusPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "hephaestus";

    @Override
    public void init() {
        IEventBus bus = ModList.get().getModContainerById(KubeJSInfinityExtras.MOD_ID).map(ModContainer::getEventBus).orElse(null);

        if (bus == null) {
            KubeJSInfinityExtras.LOGGER.error("Could not find the KubeJS Infinity Extras event bus; scripted smeltery blocks won't have block entities");
            return;
        }

        bus.addListener(HephaestusPlugin::addBlockEntityBlocks);

        if (FMLEnvironment.dist.isClient()) {
            HephaestusClient.register(bus);
        }
    }

    private static void addBlockEntityBlocks(BlockEntityTypeAddBlocksEvent event) {
        for (SmelteryBlockBuilder builder : SmelteryBlockBuilder.WITH_BLOCK_ENTITY) {
            Block block = builder.getOrNull();

            if (block != null && builder.blockEntityType() != null) {
                try {
                    event.modify(builder.blockEntityType(), block);
                } catch (Exception ex) {
                    KubeJSInfinityExtras.LOGGER.error("Failed to add scripted smeltery block '{}' to block entity type '{}'", builder.id, builder.blockEntityType().location(), ex);
                }
            }
        }
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(HephaestusEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String category : HephaestusRegistryKubeEvent.CATEGORIES) {
            HephaestusRegistryKubeEvent event = new HephaestusRegistryKubeEvent(category);

            try {
                HephaestusEvents.REGISTRY.post(ScriptType.STARTUP, category, event);
            } catch (Exception ex) {
                HephaestusJson.error("Failed to run HephaestusEvents.registry('" + category + "')", ex);
            } finally {
                event.finish();
            }
        }
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.FLUID, reg -> reg.add(id("molten"), MoltenFluidBuilder.class, MoltenFluidBuilder::new));
        registry.of(Registries.ITEM, reg -> reg.add(id("cast"), CastItemBuilder.class, CastItemBuilder::new));
        registry.of(Registries.BLOCK, reg -> {
            reg.add(id("smeltery_wall"), SmelteryWallBlockBuilder.class, SmelteryWallBlockBuilder::new);
            reg.add(id("smeltery_tank"), SmelteryTankBlockBuilder.class, SmelteryTankBlockBuilder::new);
            reg.add(id("smeltery_drain"), SmelteryIoBlockBuilder.class, SmelteryIoBlockBuilder::new);
            reg.add(id("smeltery_controller"), SmelteryControllerBlockBuilder.class, SmelteryControllerBlockBuilder::new);
        });
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        Map<ResourceLocation, FuelBuilder> fuels = new LinkedHashMap<>();

        for (MoltenFluidBuilder fluid : MoltenFluidBuilder.ALL) {
            if (fluid.getFuelTemperature() > 0) {
                fuels.put(fluid.id, new FuelBuilder(fluid.id).temperature(fluid.getFuelTemperature()));
            }
        }

        fuels.putAll(FuelBuilder.ALL);

        for (FuelBuilder fuel : fuels.values()) {
            try {
                fuel.generate(generator);
            } catch (Exception ex) {
                HephaestusJson.error("Failed to generate the Hephaestus fuel recipe of '" + fuel.fluid + "'", ex);
            }
        }
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        if ("en_us".equals(event.lang()) && !MoltenFluidBuilder.ALL.isEmpty()) {
            event.add(KubeJSInfinityExtras.MOD_ID, MoltenFluidBuilder.BUCKET_KEY, "%s Bucket");
        }
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace namespace = registry.namespace(MOD_ID);
        namespace.register("melting", HephaestusSchemas.MELTING);
        namespace.register("alloying", HephaestusSchemas.ALLOYING);
        namespace.register("casting_table", HephaestusSchemas.CASTING_TABLE);
        namespace.register("casting_basin", HephaestusSchemas.CASTING_BASIN);
        namespace.register("entity_melting", HephaestusSchemas.ENTITY_MELTING);
    }
}
