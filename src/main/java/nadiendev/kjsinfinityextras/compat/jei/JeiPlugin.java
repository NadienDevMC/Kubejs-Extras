package nadiendev.kjsinfinityextras.compat.jei;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

public class JeiPlugin implements KubeJSPlugin {
    @Override
    public void init() {
        if (FMLEnvironment.dist.isClient()) {
            ClientOnly.registerCommands();
        }
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(JEIEvents.GROUP);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        if (bindings.type().isClient()) {
            bindings.add("JEIHelpers", JEIHelpers.class);
        }
    }

    private static final class ClientOnly {
        static void registerCommands() {
            NeoForge.EVENT_BUS.addListener(JeiClientCommands::register);
        }
    }
}
