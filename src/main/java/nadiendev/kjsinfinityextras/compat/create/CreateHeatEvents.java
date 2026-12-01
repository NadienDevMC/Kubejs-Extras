package nadiendev.kjsinfinityextras.compat.create;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface CreateHeatEvents {
    EventGroup GROUP = EventGroup.of("CreateHeatEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> CreateHeatKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
