package nadiendev.kjsinfinityextras.compat.minecraft;

import dev.latvian.mods.kubejs.item.ItemPredicate;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.portal.PortalShape;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class NetherPortalRules {
    private static volatile NetherPortalRules current = new NetherPortalRules();
    private static boolean igniting;

    final List<ItemPredicate> activators = new ArrayList<>();
    final Set<ResourceKey<Level>> dimensions = new LinkedHashSet<>(List.of(Level.OVERWORLD, Level.NETHER));
    boolean consume = true;
    int damage;
    boolean fireLights = true;
    boolean requireSneaking;
    ResourceLocation sound = ResourceLocation.withDefaultNamespace("block.portal.trigger");
    float volume = 0.5F;
    float pitch = 1.0F;
    private boolean warnedSound;

    static void set(NetherPortalRules rules) {
        current = rules;
    }

    private boolean isActivator(ItemStack stack) {
        for (ItemPredicate predicate : activators) {
            try {
                if (predicate.test(stack)) {
                    return true;
                }
            } catch (Exception ignored) {
            }
        }

        return false;
    }

    static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        NetherPortalRules rules = current;

        if (rules.activators.isEmpty() || event.isCanceled()) {
            return;
        }

        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        Level level = event.getLevel();
        Direction face = event.getFace();

        if (stack.isEmpty() || face == null || !rules.dimensions.contains(level.dimension()) || !rules.isActivator(stack)) {
            return;
        }

        if (rules.requireSneaking && !player.isShiftKeyDown()) {
            return;
        }

        BlockPos pos = event.getPos().relative(face);
        BlockState inside = level.getBlockState(pos);

        if (!(inside.isAir() || inside.is(BlockTags.FIRE)) || !player.mayUseItemAt(pos, face, stack)) {
            return;
        }

        Optional<PortalShape> shape = PortalShape.findEmptyPortalShape(level, pos, Direction.Axis.X);

        if (shape.isEmpty()) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));

        if (level.isClientSide()) {
            return;
        }

        igniting = true;

        try {
            shape = EventHooks.onTrySpawnPortal(level, pos, shape);
        } finally {
            igniting = false;
        }

        if (shape.isEmpty()) {
            return;
        }

        shape.get().createPortalBlocks();
        level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
        rules.playSound(level, pos);

        if (!player.hasInfiniteMaterials()) {
            if (rules.damage > 0 && stack.isDamageableItem()) {
                stack.hurtAndBreak(rules.damage, player, LivingEntity.getSlotForHand(event.getHand()));
            } else if (rules.consume) {
                stack.shrink(1);
            }
        }
    }

    private void playSound(Level level, BlockPos pos) {
        if (sound == null) {
            return;
        }

        var event = BuiltInRegistries.SOUND_EVENT.getOptional(sound);

        if (event.isPresent()) {
            level.playSound(null, pos, event.get(), SoundSource.BLOCKS, volume, pitch);
        } else if (!warnedSound) {
            warnedSound = true;
            ConsoleJS.SERVER.warn("PortalEvents.nether: unknown sound '" + sound + "', the portal was lit silently");
        }
    }

    static void onPortalSpawn(BlockEvent.PortalSpawnEvent event) {
        if (!igniting && !current.fireLights) {
            event.setCanceled(true);
        }
    }
}
