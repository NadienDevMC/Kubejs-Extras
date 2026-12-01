package nadiendev.kjsinfinityextras.compat.ftbchunks;

import dev.ftb.mods.ftbchunks.api.ClaimedChunk;
import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class FtbChunksPlugin implements KubeJSPlugin {
    private static final Map<UUID, Tracked> TRACKED = new HashMap<>();

    private record Tracked(ChunkDimPos pos, @Nullable UUID team) {
    }

    @Override
    public void init() {
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, FtbChunksPlugin::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, e -> TRACKED.remove(e.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, e -> TRACKED.clear());
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(FtbChunksExtrasEvents.GROUP);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        if (bindings.type().isServer()) {
            bindings.add("FTBChunksExtras", FtbChunksBindings.class);
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
            || !(FtbChunksExtrasEvents.ENTERED_CLAIM.hasListeners() || FtbChunksExtrasEvents.LEFT_CLAIM.hasListeners())) {
            return;
        }

        try {
            if (!FTBChunksAPI.api().isManagerLoaded()) {
                return;
            }

            ChunkDimPos pos = new ChunkDimPos(player);
            Tracked previous = TRACKED.get(player.getUUID());

            if (previous != null && previous.pos.equals(pos)) {
                return;
            }

            ClaimedChunk chunk = FTBChunksAPI.api().getManager().getChunk(pos);
            Team team = chunk == null ? null : chunk.getTeamData().getTeam();
            UUID teamId = team == null ? null : team.getTeamId();
            TRACKED.put(player.getUUID(), new Tracked(pos, teamId));

            if (previous == null || Objects.equals(previous.team, teamId)) {
                return;
            }

            if (previous.team != null) {
                ClaimedChunk oldChunk = FTBChunksAPI.api().getManager().getChunk(previous.pos);
                Team oldTeam = oldChunk != null ? oldChunk.getTeamData().getTeam()
                    : FTBTeamsAPI.api().getManager().getTeamByID(previous.team).orElse(null);

                if (oldTeam != null) {
                    FtbChunksExtrasEvents.LEFT_CLAIM.post(ScriptType.SERVER, new ClaimBorderKubeEvent(player, oldTeam, oldChunk));
                }
            }

            if (team != null) {
                FtbChunksExtrasEvents.ENTERED_CLAIM.post(ScriptType.SERVER, new ClaimBorderKubeEvent(player, team, chunk));
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("FTBChunksExtrasEvents enteredClaim/leftClaim failed", ex);
        }
    }
}
