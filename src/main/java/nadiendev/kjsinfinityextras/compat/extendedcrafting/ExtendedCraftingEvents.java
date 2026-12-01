package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface ExtendedCraftingEvents {
    EventGroup GROUP = EventGroup.of("ExtendedCraftingEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> ExtendedCraftingRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
