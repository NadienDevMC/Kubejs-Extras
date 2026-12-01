package nadiendev.kjsinfinityextras.compat.ftbchunks;

import dev.ftb.mods.ftbchunks.api.ClaimedChunk;
import dev.ftb.mods.ftbteams.api.Team;
import dev.latvian.mods.kubejs.player.KubePlayerEvent;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public class ClaimBorderKubeEvent implements KubePlayerEvent {
    private final ServerPlayer player;
    private final Team team;
    @Nullable
    private final ClaimedChunk chunk;

    public ClaimBorderKubeEvent(ServerPlayer player, Team team, @Nullable ClaimedChunk chunk) {
        this.player = player;
        this.team = team;
        this.chunk = chunk;
    }

    @Override
    public ServerPlayer getEntity() {
        return player;
    }

    public Team getTeam() {
        return team;
    }

    public String getTeamName() {
        return team.getName().getString();
    }

    public String getTeamId() {
        return team.getTeamId().toString();
    }

    @Nullable
    public ClaimedChunk getChunk() {
        return chunk;
    }

    public boolean isMemberOrAlly() {
        return team.getMembers().contains(player.getUUID()) || chunk != null && chunk.getTeamData().isAlly(player.getUUID());
    }
}
