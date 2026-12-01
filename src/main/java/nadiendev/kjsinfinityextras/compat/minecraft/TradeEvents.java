package nadiendev.kjsinfinityextras.compat.minecraft;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;
import net.minecraft.resources.ResourceLocation;

public interface TradeEvents {
    EventGroup GROUP = EventGroup.of("TradeEvents");

    TargetedEventHandler<ResourceLocation> VILLAGER = GROUP.server("villager", () -> VillagerTradesKubeEvent.class).requiredTarget(EventTargetType.ID);

    EventHandler WANDERER = GROUP.server("wanderer", () -> WandererTradesKubeEvent.class);
}
