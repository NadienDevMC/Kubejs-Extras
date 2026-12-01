package nadiendev.kjsinfinityextras.compat.farmingforblockheads;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface FarmingForBlockheadsEvents {
    EventGroup GROUP = EventGroup.of("FarmingForBlockheadsEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> MarketRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
