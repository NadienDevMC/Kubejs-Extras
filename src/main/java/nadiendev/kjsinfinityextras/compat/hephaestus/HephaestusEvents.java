package nadiendev.kjsinfinityextras.compat.hephaestus;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface HephaestusEvents {
    EventGroup GROUP = EventGroup.of("HephaestusEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> HephaestusRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
