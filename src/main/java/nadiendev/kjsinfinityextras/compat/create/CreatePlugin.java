package nadiendev.kjsinfinityextras.compat.create;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

public class CreatePlugin implements KubeJSPlugin {
    private static boolean listenersRegistered;

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(CreateHeatEvents.GROUP);
    }

    @Override
    public void initStartup() {
        BasinHeat.RULES.clear();
        BoilerHeat.RULES.clear();

        for (String system : CreateHeatKubeEvent.SYSTEMS) {
            try {
                CreateHeatEvents.REGISTRY.post(ScriptType.STARTUP, system, new CreateHeatKubeEvent(system));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run CreateHeatEvents.registry('{}')", system, ex);
            }
        }

        registerListeners();
    }

    private static synchronized void registerListeners() {
        if (listenersRegistered) {
            return;
        }

        listenersRegistered = true;
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, event -> {
            BasinHeat.RULES.invalidate();
            BoilerHeat.invalidate();
        });

        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, event -> BoilerHeat.install());
        IEventBus modBus = ModList.get().getModContainerById(KubeJSInfinityExtras.MOD_ID).map(ModContainer::getEventBus).orElse(null);

        if (modBus != null) {
            modBus.addListener(FMLLoadCompleteEvent.class, event -> event.enqueueWork(() -> {
                BoilerHeat.install();
                checkBasinMixin();
            }));
        }
    }

    private static void checkBasinMixin() {
        if (!BasinHeat.RULES.isEmpty() && !BasinHeat.mixinApplied()) {
            ConsoleJS.STARTUP.error("CreateHeatEvents.registry('basin'): the basin heat mixin is not active (kjsinfinityextras-create.mixins.json is not declared in neoforge.mods.toml), basin heat entries are ignored");
        }
    }
}
