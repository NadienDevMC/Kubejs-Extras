package nadiendev.kjsinfinityextras.compat.curios;

import dev.latvian.mods.kubejs.player.KubePlayerEvent;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.world.entity.player.Player;

import java.util.Map;

public class CuriosExtrasKubeEvent implements KubePlayerEvent {
    private final Player player;
    private final String target;
    private final Map<String, Integer> changes;

    CuriosExtrasKubeEvent(Player player, String target, Map<String, Integer> changes) {
        this.player = player;
        this.target = target;
        this.changes = changes;
    }

    @Override
    public Player getEntity() {
        return player;
    }

    public CuriosExtrasKubeEvent add_slot(String slot, int amount) {
        if (!CuriosSlotChanges.ADD.equals(target)) {
            ConsoleJS.SERVER.error("CuriosEvents.extras('" + target + "'): add_slot() belongs in CuriosEvents.extras('add_slots', ...)");
            return this;
        }

        return change(slot, Math.max(0, amount));
    }

    public CuriosExtrasKubeEvent remove_slot(String slot, int amount) {
        if (!CuriosSlotChanges.REMOVE.equals(target)) {
            ConsoleJS.SERVER.error("CuriosEvents.extras('" + target + "'): remove_slot() belongs in CuriosEvents.extras('remove_slots', ...)");
            return this;
        }

        return change(slot, -Math.max(0, amount));
    }

    private CuriosExtrasKubeEvent change(String slot, int amount) {
        if (slot == null || slot.isBlank()) {
            ConsoleJS.SERVER.error("CuriosEvents.extras: a slot name is needed");
            return this;
        }

        changes.merge(CuriosRegistryKubeEvent.parseId(slot).getPath(), amount, Integer::sum);
        return this;
    }

    @HideFromJS
    public String target() {
        return target;
    }
}
