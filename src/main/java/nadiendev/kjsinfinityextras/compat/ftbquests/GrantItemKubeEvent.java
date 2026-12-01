package nadiendev.kjsinfinityextras.compat.ftbquests;

import dev.latvian.mods.kubejs.level.KubeLevelEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class GrantItemKubeEvent implements KubeLevelEvent {
    @Nullable
    private final ServerPlayer player;
    private final UUID playerId;
    private final ServerLevel level;
    @Nullable
    private final BlockEntity opener;
    private final ItemStack item;

    public GrantItemKubeEvent(@Nullable ServerPlayer player, UUID playerId, ServerLevel level, @Nullable BlockEntity opener, ItemStack item) {
        this.player = player;
        this.playerId = playerId;
        this.level = level;
        this.opener = opener;
        this.item = item;
    }

    @Override
    public ServerLevel getLevel() {
        return level;
    }

    @Nullable
    public ServerPlayer getPlayer() {
        return player;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    @Nullable
    public BlockEntity getOpener() {
        return opener;
    }

    public boolean isAutomated() {
        return opener != null;
    }

    public ItemStack getItem() {
        return item.copy();
    }
}
