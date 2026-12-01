package nadiendev.kjsinfinityextras.compat.curios;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;

public class CurioContext {
    private final SlotContext slotContext;
    private final ItemStack stack;
    private final ItemStack otherStack;

    public CurioContext(SlotContext slotContext, ItemStack stack, ItemStack otherStack) {
        this.slotContext = slotContext;
        this.stack = stack;
        this.otherStack = otherStack == null ? ItemStack.EMPTY : otherStack;
    }

    public LivingEntity getEntity() {
        return slotContext.entity();
    }

    @Nullable
    public Player getPlayer() {
        return slotContext.entity() instanceof Player player ? player : null;
    }

    public ItemStack getStack() {
        return stack;
    }

    public ItemStack getOtherStack() {
        return otherStack;
    }

    public String getSlot() {
        return slotContext.identifier();
    }

    public int getIndex() {
        return slotContext.index();
    }

    public boolean isCosmetic() {
        return slotContext.cosmetic();
    }

    public boolean isVisible() {
        return slotContext.visible();
    }

    public Level getLevel() {
        return slotContext.entity().level();
    }

    public boolean isClientSide() {
        return slotContext.entity().level().isClientSide();
    }

    @Nullable
    public MinecraftServer getServer() {
        return slotContext.entity().getServer();
    }

    public SlotContext getSlotContext() {
        return slotContext;
    }
}
