package nadiendev.kjsinfinityextras.compat.adastra;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface AdAstraEvents {
    EventGroup GROUP = EventGroup.of("AdAstraEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> AdAstraRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
