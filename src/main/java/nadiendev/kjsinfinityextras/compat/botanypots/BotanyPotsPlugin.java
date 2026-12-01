package nadiendev.kjsinfinityextras.compat.botanypots;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugins;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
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
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;

import java.util.List;

public class BotanyPotsPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "botanypots";
    private static final String KJS_BOTANY_POTS_PLUGIN = "com.bobvarioa.kjsbotanypots.KJSBotanyPotsPlugin";

    @Override
    public void init() {
        IEventBus bus = ModList.get().getModContainerById(KubeJSInfinityExtras.MOD_ID).map(ModContainer::getEventBus).orElse(null);

        if (bus != null) {
            bus.addListener(BotanyPotsPlugin::addPotBlocks);
        } else {
            KubeJSInfinityExtras.LOGGER.error("Could not find the KubeJS Infinity Extras event bus; scripted botany pots won't have a block entity");
        }
    }

    private static void addPotBlocks(BlockEntityTypeAddBlocksEvent event) {
        for (PotBlockBuilder builder : PotBlockBuilder.ALL) {
            Block block = builder.getOrNull();

            if (block != null) {
                try {
                    event.modify(builder.blockEntityType(), block);
                } catch (Exception ex) {
                    KubeJSInfinityExtras.LOGGER.error("Failed to add scripted pot '{}' to block entity type '{}'", builder.id, builder.blockEntityType().location(), ex);
                }
            }
        }
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(BotanyPotsEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String category : BotanyPotsRegistryKubeEvent.CATEGORIES) {
            try {
                BotanyPotsEvents.REGISTRY.post(ScriptType.STARTUP, category, new BotanyPotsRegistryKubeEvent(category));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run BotanyPotsEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.BLOCK, reg -> reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "pot"), PotBlockBuilder.class, PotBlockBuilder::new));
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        BotanyPotsComponents.ALL.forEach(registry::register);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace namespace = registry.namespace(MOD_ID);
        namespace.register("crop", BotanyPotsSchemas.CROP);
        namespace.register("soil", BotanyPotsSchemas.SOIL);
        namespace.register("fertilizer", BotanyPotsSchemas.FERTILIZER);
        namespace.register("block_derived_crop", BotanyPotsSchemas.BLOCK_DERIVED_CROP);
        namespace.register("block_derived_soil", BotanyPotsSchemas.BLOCK_DERIVED_SOIL);
        namespace.register("pot_interaction", BotanyPotsSchemas.POT_INTERACTION);
        warnIfOverridden();
    }

    private void warnIfOverridden() {
        List<KubeJSPlugin> plugins = KubeJSPlugins.getAll();
        int ours = plugins.indexOf(this);

        for (int i = ours + 1; i < plugins.size(); i++) {
            if (plugins.get(i).getClass().getName().equals(KJS_BOTANY_POTS_PLUGIN)) {
                KubeJSInfinityExtras.LOGGER.warn("KubeJS Botany Pots loads after KubeJS Infinity Extras and replaces the botanypots crop/soil/fertilizer schemas; "
                    + "the extra options (lightLevel, yieldScale, function, potPredicate, cooldown, sound...) are unavailable for those three types");
                return;
            }
        }
    }
}
