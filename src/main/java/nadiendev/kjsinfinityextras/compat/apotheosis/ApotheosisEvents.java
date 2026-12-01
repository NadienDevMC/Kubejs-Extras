package nadiendev.kjsinfinityextras.compat.apotheosis;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface ApotheosisEvents {
    EventGroup GROUP = EventGroup.of("ApotheosisEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> ApotheosisRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
