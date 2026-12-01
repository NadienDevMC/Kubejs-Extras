package nadiendev.kjsinfinityextras.compat.ftbquests;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;

public interface FtbQuestsExtrasEvents {
    EventGroup GROUP = EventGroup.of("FTBQuestsExtrasEvents");

    TargetedEventHandler<String> REWARD_CLAIM = GROUP.server("rewardClaim", () -> RewardClaimKubeEvent.class)
        .supportsTarget(EventTargetType.STRING).hasResult();
    EventHandler GRANT_ITEM = GROUP.server("grantItem", () -> GrantItemKubeEvent.class).hasResult();
    TargetedEventHandler<String> OPEN_LOOT_CRATE = GROUP.server("openLootCrate", () -> OpenLootCrateKubeEvent.class)
        .supportsTarget(EventTargetType.STRING).hasResult();
}
