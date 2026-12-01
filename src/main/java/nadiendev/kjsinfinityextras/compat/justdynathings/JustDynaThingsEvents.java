package nadiendev.kjsinfinityextras.compat.justdynathings;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface JustDynaThingsEvents {
    EventGroup GROUP = EventGroup.of("JustDynaThingsEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> JustDynaThingsRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
