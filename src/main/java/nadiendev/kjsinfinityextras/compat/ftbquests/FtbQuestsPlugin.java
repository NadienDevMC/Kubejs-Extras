package nadiendev.kjsinfinityextras.compat.ftbquests;

import dev.architectury.event.CompoundEventResult;
import dev.ftb.mods.ftbquests.events.ClaimRewardEvent;
import dev.ftb.mods.ftbquests.events.OpenLootCrateEvent;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.event.EventResult;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import dev.ftb.mods.ftbquests.quest.loot.LootCrate;

import java.util.Optional;
import java.util.UUID;

public class FtbQuestsPlugin implements KubeJSPlugin {
    @Override
    public void init() {
        ClaimRewardEvent.Pre.EVENT.register(FtbQuestsPlugin::onClaimReward);
        ClaimRewardEvent.GrantItem.EVENT.register(FtbQuestsPlugin::onGrantItem);
        OpenLootCrateEvent.EVENT.register(FtbQuestsPlugin::onOpenLootCrate);
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(FtbQuestsExtrasEvents.GROUP);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        if (bindings.type().isServer()) {
            bindings.add("FTBQuestsExtras", FtbQuestsBindings.class);
        }
    }

    private static dev.architectury.event.EventResult onClaimReward(Reward reward, ServerPlayer player) {
        if (!FtbQuestsExtrasEvents.REWARD_CLAIM.hasListeners()) {
            return dev.architectury.event.EventResult.pass();
        }

        try {
            RewardClaimKubeEvent event = new RewardClaimKubeEvent(reward, player);

            if (FtbQuestsExtrasEvents.REWARD_CLAIM.post(ScriptType.SERVER, reward.getCodeString(), event).interruptFalse()) {
                return dev.architectury.event.EventResult.interruptFalse();
            }

            for (String tag : reward.getTags()) {
                if (FtbQuestsExtrasEvents.REWARD_CLAIM.post(ScriptType.SERVER, "#" + tag, event).interruptFalse()) {
                    return dev.architectury.event.EventResult.interruptFalse();
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("FTBQuestsExtrasEvents.rewardClaim failed", ex);
        }

        return dev.architectury.event.EventResult.pass();
    }

    private static dev.architectury.event.EventResult onGrantItem(ServerPlayer player, UUID playerId, ServerLevel level, BlockEntity opener, ItemStack stack) {
        if (!FtbQuestsExtrasEvents.GRANT_ITEM.hasListeners()) {
            return dev.architectury.event.EventResult.pass();
        }

        try {
            EventResult result = FtbQuestsExtrasEvents.GRANT_ITEM.post(ScriptType.SERVER, new GrantItemKubeEvent(player, playerId, level, opener, stack));

            if (result.interruptFalse()) {
                return dev.architectury.event.EventResult.interruptFalse();
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("FTBQuestsExtrasEvents.grantItem failed", ex);
        }

        return dev.architectury.event.EventResult.pass();
    }

    private static CompoundEventResult<Optional<Component>> onOpenLootCrate(Player player, UUID playerId, Level level, LootCrate crate, BlockEntity opener, boolean simulate) {
        if (level == null || level.isClientSide || !FtbQuestsExtrasEvents.OPEN_LOOT_CRATE.hasListeners()) {
            return CompoundEventResult.pass();
        }

        try {
            OpenLootCrateKubeEvent event = new OpenLootCrateKubeEvent(player, playerId, level, crate, opener, simulate);

            if (FtbQuestsExtrasEvents.OPEN_LOOT_CRATE.post(ScriptType.SERVER, crate.getStringID(), event).interruptFalse()) {
                return CompoundEventResult.interruptFalse(Optional.ofNullable(event.getFailureMessage()));
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("FTBQuestsExtrasEvents.openLootCrate failed", ex);
        }

        return CompoundEventResult.pass();
    }
}
