package nadiendev.kjsinfinityextras.compat.ftbchunks;

import dev.ftb.mods.ftbchunks.api.ChunkTeamData;
import dev.ftb.mods.ftbchunks.api.ClaimResult;
import dev.ftb.mods.ftbchunks.api.ClaimedChunk;
import dev.ftb.mods.ftbchunks.api.ClaimedChunkManager;
import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftbchunks.api.Protection;
import dev.ftb.mods.ftbchunks.data.ChunkTeamDataImpl;
import dev.ftb.mods.ftbchunks.data.ClaimedChunkManagerImpl;
import dev.ftb.mods.ftbchunks.net.SendGeneralDataPacket;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public final class FtbChunksBindings {
    private static final String SUCCESS = "success";

    private FtbChunksBindings() {
    }

    public static boolean isClaimed(Level level, BlockPos pos) {
        return getClaim(level, pos) != null;
    }

    @Nullable
    public static ClaimedChunk getClaim(Level level, BlockPos pos) {
        ClaimedChunkManager manager = manager();
        return manager == null ? null : manager.getChunk(new ChunkDimPos(level, pos));
    }

    @Nullable
    public static String getOwnerName(Level level, BlockPos pos) {
        ClaimedChunk chunk = getClaim(level, pos);
        return chunk == null ? null : chunk.getTeamData().getTeam().getName().getString();
    }

    @Nullable
    public static String getOwnerId(Level level, BlockPos pos) {
        ClaimedChunk chunk = getClaim(level, pos);
        return chunk == null ? null : chunk.getTeamData().getTeam().getTeamId().toString();
    }

    public static boolean isForceLoaded(Level level, BlockPos pos) {
        ClaimedChunkManager manager = manager();
        return manager != null && manager.isChunkForceLoaded(new ChunkDimPos(level, pos));
    }

    public static boolean isMemberOrAlly(Level level, BlockPos pos, ServerPlayer player) {
        ClaimedChunk chunk = getClaim(level, pos);
        return chunk != null && (chunk.getTeamData().isTeamMember(player.getUUID()) || chunk.getTeamData().isAlly(player.getUUID()));
    }

    public static boolean allowsPvp(Level level, BlockPos pos) {
        ClaimedChunk chunk = getClaim(level, pos);
        return chunk == null || chunk.getTeamData().allowPVP();
    }

    public static boolean allowsExplosions(Level level, BlockPos pos) {
        ClaimedChunk chunk = getClaim(level, pos);
        return chunk == null || chunk.getTeamData().canExplosionsDamageTerrain();
    }

    public static boolean allowsMobGriefing(Level level, BlockPos pos) {
        ClaimedChunk chunk = getClaim(level, pos);
        return chunk == null || chunk.getTeamData().allowMobGriefing();
    }

    public static String claim(ServerPlayer player, BlockPos pos) {
        ChunkTeamData data = teamData(player);
        return data == null ? "ftbchunks.claim_result.not_owner" : result(data.claim(player.createCommandSourceStack(), new ChunkDimPos(player.level(), pos), false));
    }

    public static String unclaim(ServerPlayer player, BlockPos pos) {
        ChunkTeamData data = teamData(player);
        return data == null ? "ftbchunks.claim_result.not_owner" : result(data.unclaim(player.createCommandSourceStack(), new ChunkDimPos(player.level(), pos), false, false));
    }

    public static String forceLoad(ServerPlayer player, BlockPos pos) {
        ChunkTeamData data = teamData(player);
        return data == null ? "ftbchunks.claim_result.not_owner" : result(data.forceLoad(player.createCommandSourceStack(), new ChunkDimPos(player.level(), pos), false, false));
    }

    public static String unforceLoad(ServerPlayer player, BlockPos pos) {
        ChunkTeamData data = teamData(player);
        return data == null ? "ftbchunks.claim_result.not_owner" : result(data.unForceLoad(player.createCommandSourceStack(), new ChunkDimPos(player.level(), pos), false, false));
    }

    public static boolean adminUnclaim(Level level, BlockPos pos) {
        ClaimedChunk chunk = getClaim(level, pos);

        if (chunk == null || level.getServer() == null) {
            return false;
        }

        chunk.getTeamData().unclaim(level.getServer().createCommandSourceStack(), chunk.getPos(), false, true);
        return true;
    }

    public static int getExtraClaimChunks(ServerPlayer player) {
        ChunkTeamDataImpl personal = personal(player);
        return personal == null ? 0 : personal.getExtraClaimChunks();
    }

    public static void setExtraClaimChunks(ServerPlayer player, int amount) {
        ChunkTeamDataImpl personal = personal(player);

        if (personal != null) {
            personal.setExtraClaimChunks(Math.max(0, amount));
            refreshLimits(player, personal);
        }
    }

    public static void addExtraClaimChunks(ServerPlayer player, int amount) {
        setExtraClaimChunks(player, getExtraClaimChunks(player) + amount);
    }

    public static int getExtraForceLoadChunks(ServerPlayer player) {
        ChunkTeamDataImpl personal = personal(player);
        return personal == null ? 0 : personal.getExtraForceLoadChunks();
    }

    public static void setExtraForceLoadChunks(ServerPlayer player, int amount) {
        ChunkTeamDataImpl personal = personal(player);

        if (personal != null) {
            personal.setExtraForceLoadChunks(Math.max(0, amount));
            refreshLimits(player, personal);
        }
    }

    public static void addExtraForceLoadChunks(ServerPlayer player, int amount) {
        setExtraForceLoadChunks(player, getExtraForceLoadChunks(player) + amount);
    }

    public static int getMaxClaimChunks(ServerPlayer player) {
        ChunkTeamData data = teamData(player);
        return data == null ? 0 : data.getMaxClaimChunks();
    }

    public static int getMaxForceLoadChunks(ServerPlayer player) {
        ChunkTeamData data = teamData(player);
        return data == null ? 0 : data.getMaxForceLoadChunks();
    }

    public static int getClaimedCount(ServerPlayer player) {
        ChunkTeamData data = teamData(player);
        return data == null ? 0 : data.getClaimedChunks().size();
    }

    public static int getForceLoadedCount(ServerPlayer player) {
        ChunkTeamData data = teamData(player);
        return data == null ? 0 : data.getForceLoadedChunks().size();
    }

    public static boolean isProtected(ServerPlayer player, BlockPos pos, String type) {
        ClaimedChunkManager manager = manager();
        Protection protection = protection(type);
        return manager != null && protection != null && manager.shouldPreventInteraction(player, InteractionHand.MAIN_HAND, pos, protection, null);
    }

    public static boolean getBypassProtection(ServerPlayer player) {
        ClaimedChunkManager manager = manager();
        return manager != null && manager.getBypassProtection(player.getUUID());
    }

    public static void setBypassProtection(ServerPlayer player, boolean bypass) {
        ClaimedChunkManager manager = manager();

        if (manager != null) {
            manager.setBypassProtection(player.getUUID(), bypass);
        }
    }

    @Nullable
    private static ClaimedChunkManager manager() {
        if (!FTBChunksAPI.api().isManagerLoaded()) {
            ConsoleJS.SERVER.error("FTBChunksExtras: the FTB Chunks claim manager is not loaded (only usable while a server is running)");
            return null;
        }

        return FTBChunksAPI.api().getManager();
    }

    @Nullable
    private static ChunkTeamData teamData(ServerPlayer player) {
        ClaimedChunkManager manager = manager();
        return manager == null ? null : manager.getOrCreateData(player);
    }

    @Nullable
    private static ChunkTeamDataImpl personal(ServerPlayer player) {
        ClaimedChunkManager manager = manager();

        if (manager instanceof ClaimedChunkManagerImpl impl) {
            ChunkTeamDataImpl data = impl.getPersonalData(player.getUUID());

            if (data == null) {
                ConsoleJS.SERVER.error("FTBChunksExtras: no personal FTB Chunks data for " + player.getGameProfile().getName());
            }

            return data;
        }

        return null;
    }

    private static void refreshLimits(ServerPlayer player, ChunkTeamDataImpl personal) {
        personal.markDirty();

        if (manager() instanceof ClaimedChunkManagerImpl impl) {
            ChunkTeamDataImpl team = impl.getOrCreateData(player);
            team.updateLimits();
            SendGeneralDataPacket.send(team, player);
        }
    }

    private static String result(@Nullable ClaimResult result) {
        return result == null || result.isSuccess() || result instanceof ClaimedChunk ? SUCCESS : result.getResultId();
    }

    @Nullable
    private static Protection protection(String type) {
        Protection protection = switch (type.toLowerCase(Locale.ROOT)) {
            case "edit_block" -> Protection.EDIT_BLOCK;
            case "interact_block" -> Protection.INTERACT_BLOCK;
            case "right_click_item" -> Protection.RIGHT_CLICK_ITEM;
            case "edit_fluid" -> Protection.EDIT_FLUID;
            case "interact_entity" -> Protection.INTERACT_ENTITY;
            case "attack_nonliving_entity" -> Protection.ATTACK_NONLIVING_ENTITY;
            case "edit_and_interact_block" -> Protection.EDIT_AND_INTERACT_BLOCK;
            default -> null;
        };

        if (protection == null) {
            ConsoleJS.SERVER.error("FTBChunksExtras.isProtected: unknown protection type '" + type + "'");
        }

        return protection;
    }
}
