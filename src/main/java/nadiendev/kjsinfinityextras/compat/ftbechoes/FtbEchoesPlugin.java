package nadiendev.kjsinfinityextras.compat.ftbechoes;

import dev.ftb.mods.ftbechoes.echo.EchoManager;
import dev.ftb.mods.ftbechoes.net.SyncEchoesMessage;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.Set;

public class FtbEchoesPlugin implements KubeJSPlugin {
    private static volatile Set<ResourceLocation> removed = Set.of();

    @Override
    public void init() {
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, FtbEchoesPlugin::onDataLoaded);
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(FtbEchoesExtrasEvents.GROUP);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        if (bindings.type().isServer()) {
            bindings.add("FTBEchoesExtras", FtbEchoesBindings.class);
        }
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        removed = Set.of();

        if (!FtbEchoesExtrasEvents.ECHOES.hasListeners()) {
            return;
        }

        EchoDefinitionsKubeEvent event = new EchoDefinitionsKubeEvent();

        try {
            FtbEchoesExtrasEvents.ECHOES.post(ScriptType.SERVER, event);
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("FTBEchoesExtrasEvents.echoes failed", ex);
        }

        for (EchoBuilder builder : event.created.values()) {
            try {
                generator.json(builder.id.withPrefix("echo_definitions/"), builder.toJson());
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate FTB Echoes definition '{}'", builder.id, ex);
            }
        }

        removed = Set.copyOf(event.removed);
    }

    private static void onDataLoaded(TagsUpdatedEvent event) {
        Set<ResourceLocation> ids = removed;

        if (ids.isEmpty() || event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
            return;
        }

        EchoManager manager = EchoManager.getServerInstance();

        if (manager == null) {
            return;
        }

        try {
            if (manager.getEchoes().removeIf(echo -> ids.contains(echo.id()))) {
                KubeJSInfinityExtras.LOGGER.info("Removed FTB Echoes definitions: {}", ids);

                if (ServerLifecycleHooks.getCurrentServer() != null && ServerLifecycleHooks.getCurrentServer().getPlayerList() != null) {
                    PacketDistributor.sendToAllPlayers(new SyncEchoesMessage(manager.getEchoes()));
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to remove FTB Echoes definitions {}", ids, ex);
        }
    }
}
