package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface HostileNetworksEvents {
    EventGroup GROUP = EventGroup.of("HostileNetworksEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> HostileNetworksRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
