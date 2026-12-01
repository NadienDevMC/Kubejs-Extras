package nadiendev.kjsinfinityextras.compat.curios;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface CuriosEvents {
    EventGroup GROUP = EventGroup.of("CuriosEvents");

    TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> CuriosRegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);

    TargetedEventHandler<String> EXTRAS = GROUP.server("extras", () -> CuriosExtrasKubeEvent.class).requiredTarget(EventTargetType.STRING);

    TargetedEventHandler<ResourceKey<Registry<?>>> TAGS = GROUP.server("tags", () -> CuriosTagsKubeEvent.class).requiredTarget(EventTargetType.REGISTRY);
}
