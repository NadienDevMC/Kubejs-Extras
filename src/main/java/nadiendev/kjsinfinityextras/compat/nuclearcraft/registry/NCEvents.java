package nadiendev.kjsinfinityextras.compat.nuclearcraft.registry;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface NCEvents {
    EventGroup GROUP = EventGroup.of("NuclearcraftEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> NCRegistryKubeEvent.class)
        .requiredTarget(EventTargetType.STRING);
}
