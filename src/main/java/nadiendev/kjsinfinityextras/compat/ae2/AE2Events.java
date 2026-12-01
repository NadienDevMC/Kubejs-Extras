package nadiendev.kjsinfinityextras.compat.ae2;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface AE2Events {
    EventGroup GROUP = EventGroup.of("AE2Events");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> AE2RegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);

    EventHandler METEORITE = GROUP.server("meteorite", () -> AE2MeteoriteKubeEvent.class);
}
