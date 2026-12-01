package nadiendev.kjsinfinityextras.compat.botania;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import velrondevs.botania.api.BotaniaRegistries;

public class BotaniaPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "botania";

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(BotaniaExtrasEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String category : BotaniaRegistryKubeEvent.CATEGORIES) {
            try {
                BotaniaExtrasEvents.REGISTRY.post(ScriptType.STARTUP, category, new BotaniaRegistryKubeEvent(category));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run BotaniaExtrasEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.ITEM, reg -> reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "rune"), RuneItemBuilder.class, RuneItemBuilder::new));
        registry.addDefault(BotaniaRegistries.BREWS, BrewBuilder.class, BrewBuilder::new);
    }
}
