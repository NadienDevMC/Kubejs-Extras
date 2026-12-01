package nadiendev.kjsinfinityextras.compat.curios;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class CuriosSlotChanges {
    public static final String ADD = "add_slots";
    public static final String REMOVE = "remove_slots";

    private static boolean registered;

    private CuriosSlotChanges() {
    }

    static synchronized void register() {
        if (registered) {
            return;
        }

        registered = true;
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> apply(event.getEntity()));
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                MinecraftServer server = ServerLifecycleHooks.getCurrentServer();

                if (server != null) {
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        apply(player);
                    }
                }
            }
        });
    }

    static void apply(Player player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }

        try {
            Map<String, Integer> changes = new LinkedHashMap<>();

            for (String target : new String[]{ADD, REMOVE}) {
                if (CuriosEvents.EXTRAS.hasListeners(target)) {
                    CuriosEvents.EXTRAS.post(ScriptType.SERVER, target, new CuriosExtrasKubeEvent(player, target, changes));
                }
            }

            Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player);

            if (inventory.isEmpty()) {
                return;
            }

            Set<String> slots = new HashSet<>(inventory.get().getCurios().keySet());

            for (String slot : slots) {
                int amount = changes.getOrDefault(slot, 0);

                if (amount != CuriosBindings.getScriptSlots(player, slot)) {
                    CuriosBindings.setSlots(player, slot, amount);
                }
            }

            for (String slot : changes.keySet()) {
                if (!slots.contains(slot)) {
                    ConsoleJS.SERVER.warn("CuriosEvents.extras: " + player.getScoreboardName()
                        + " has no '" + slot + "' slot type (give it with CuriosEvents.registry('entities'))");
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to apply CuriosEvents.extras to {}", player.getScoreboardName(), ex);
        }
    }
}
