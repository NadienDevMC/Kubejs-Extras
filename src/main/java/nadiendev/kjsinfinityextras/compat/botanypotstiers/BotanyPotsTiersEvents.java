package nadiendev.kjsinfinityextras.compat.botanypotstiers;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface BotanyPotsTiersEvents {
    EventGroup GROUP = EventGroup.of("BotanyPotsTiersEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> BotanyPotsTiersRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
