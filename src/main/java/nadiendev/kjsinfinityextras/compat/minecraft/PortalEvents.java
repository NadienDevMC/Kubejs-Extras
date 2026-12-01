package nadiendev.kjsinfinityextras.compat.minecraft;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

public interface PortalEvents {
    EventGroup GROUP = EventGroup.of("PortalEvents");

    EventHandler NETHER = GROUP.startup("nether", () -> NetherPortalKubeEvent.class);
}
