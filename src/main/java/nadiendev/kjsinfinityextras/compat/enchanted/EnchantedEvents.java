package nadiendev.kjsinfinityextras.compat.enchanted;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface EnchantedEvents {
    EventGroup GROUP = EventGroup.of("EnchantedEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> EnchantedRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
