package nadiendev.kjsinfinityextras.compat.botanypotsmystical;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface BotanyPotsMysticalEvents {
    EventGroup GROUP = EventGroup.of("BotanyPotsMysticalEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> MysticalConfigKubeEvent.class).requiredTarget(EventTargetType.STRING);
}
