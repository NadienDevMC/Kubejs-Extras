package nadiendev.kjsinfinityextras.compat.ftbechoes;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

public interface FtbEchoesExtrasEvents {
    EventGroup GROUP = EventGroup.of("FTBEchoesExtrasEvents");

    EventHandler ECHOES = GROUP.server("echoes", () -> EchoDefinitionsKubeEvent.class);
}
