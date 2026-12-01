package nadiendev.kjsinfinityextras.compat.ftbquests;

import dev.ftb.mods.ftbquests.quest.loot.LootCrate;
import dev.latvian.mods.kubejs.level.KubeLevelEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class OpenLootCrateKubeEvent implements KubeLevelEvent {
    @Nullable
    private final Player player;
    private final UUID playerId;
    private final Level level;
    private final LootCrate crate;
    @Nullable
    private final BlockEntity opener;
    private final boolean simulate;
    @Nullable
    private Component failureMessage;

    public OpenLootCrateKubeEvent(@Nullable Player player, UUID playerId, Level level, LootCrate crate, @Nullable BlockEntity opener, boolean simulate) {
        this.player = player;
        this.playerId = playerId;
        this.level = level;
        this.crate = crate;
        this.opener = opener;
        this.simulate = simulate;
    }

    @Override
    public Level getLevel() {
        return level;
    }

    @Nullable
    public Player getPlayer() {
        return player;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public LootCrate getCrate() {
        return crate;
    }

    public String getCrateId() {
        return crate.getStringID();
    }

    @Nullable
    public BlockEntity getOpener() {
        return opener;
    }

    public boolean isAutomated() {
        return opener != null;
    }

    public boolean isSimulated() {
        return simulate;
    }

    public void setFailureMessage(@Nullable Component message) {
        this.failureMessage = message;
    }

    @Nullable
    public Component getFailureMessage() {
        return failureMessage;
    }
}
