package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

final class KubeRecipeMakerClient {
    private KubeRecipeMakerClient() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener(RegisterMenuScreensEvent.class, event -> event.register(KubeRecipeMakerMenu.TYPE.get(), KubeRecipeMakerScreen::new));
    }
}
