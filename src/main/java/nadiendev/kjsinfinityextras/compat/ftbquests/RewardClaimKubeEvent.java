package nadiendev.kjsinfinityextras.compat.ftbquests;

import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.latvian.mods.kubejs.player.KubePlayerEvent;
import net.minecraft.server.level.ServerPlayer;

public class RewardClaimKubeEvent implements KubePlayerEvent {
    private final Reward reward;
    private final ServerPlayer player;

    public RewardClaimKubeEvent(Reward reward, ServerPlayer player) {
        this.reward = reward;
        this.player = player;
    }

    @Override
    public ServerPlayer getEntity() {
        return player;
    }

    public Reward getReward() {
        return reward;
    }

    public String getRewardId() {
        return reward.getCodeString();
    }

    public String getRewardType() {
        return reward.getType().getTypeId().toString();
    }

    public Quest getQuest() {
        return reward.getQuest();
    }

    public Chapter getChapter() {
        return reward.getQuestChapter();
    }

    public boolean isTeamReward() {
        return reward.isTeamReward();
    }
}
