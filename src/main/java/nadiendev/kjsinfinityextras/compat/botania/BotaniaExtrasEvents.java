package nadiendev.kjsinfinityextras.compat.botania;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface BotaniaExtrasEvents {
    EventGroup GROUP = EventGroup.of("BotaniaExtrasEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> BotaniaRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
