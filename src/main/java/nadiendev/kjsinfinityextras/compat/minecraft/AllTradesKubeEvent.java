package nadiendev.kjsinfinityextras.compat.minecraft;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AllTradesKubeEvent implements KubeEvent {
    private static final String OWNER = "TradeEvents.villager('villager')";

    private final List<ScriptTrade> trades = new ArrayList<>();
    private final boolean reportErrors;

    AllTradesKubeEvent(boolean reportErrors) {
        this.reportErrors = reportErrors;
    }

    public ScriptTrade add(int level, ItemStack price, ItemStack output) {
        ScriptTrade trade = new ScriptTrade(OWNER, price == null ? ItemStack.EMPTY : price, output == null ? ItemStack.EMPTY : output, true);

        if (price == null || price.isEmpty() || output == null || output.isEmpty()) {
            if (reportErrors) {
                ConsoleJS.SERVER.error(OWNER + ": add() needs a price and an output item");
            }

            return trade;
        }

        if (level < 1 || level > 5) {
            if (reportErrors) {
                ConsoleJS.SERVER.error(OWNER + ": level must be 1 (novice) to 5 (master), got " + level);
            }

            return trade;
        }

        trades.add(trade);
        levels.add(level);
        return trade;
    }

    private final List<Integer> levels = new ArrayList<>();

    @HideFromJS
    List<ScriptTrade> trades() {
        return trades;
    }

    @HideFromJS
    int level(int index) {
        return levels.get(index);
    }
}
