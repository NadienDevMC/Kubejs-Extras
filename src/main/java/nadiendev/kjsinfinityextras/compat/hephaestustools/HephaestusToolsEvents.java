package nadiendev.kjsinfinityextras.compat.hephaestustools;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface HephaestusToolsEvents {
    EventGroup GROUP = EventGroup.of("HephaestusToolsEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> HephaestusToolsRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
