package nadiendev.kjsinfinityextras.compat.botanypotstiers;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

public class BotanyPotsTiersPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "botanypotstiers";

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(BotanyPotsTiersEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String category : BotanyPotsTiersRegistryKubeEvent.CATEGORIES) {
            try {
                BotanyPotsTiersEvents.REGISTRY.post(ScriptType.STARTUP, category, new BotanyPotsTiersRegistryKubeEvent(category));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run BotanyPotsTiersEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.BLOCK, reg -> reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "pot"), TieredPotBlockBuilder.class, TieredPotBlockBuilder::new));
    }
}
