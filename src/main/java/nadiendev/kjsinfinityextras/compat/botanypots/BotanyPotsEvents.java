package nadiendev.kjsinfinityextras.compat.botanypots;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface BotanyPotsEvents {
    EventGroup GROUP = EventGroup.of("BotanyPotsEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> BotanyPotsRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
