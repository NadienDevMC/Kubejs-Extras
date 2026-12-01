package nadiendev.kjsinfinityextras.compat.minecraft;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.item.ItemPredicate;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

public class WandererTradesKubeEvent implements KubeEvent {
    private static final String OWNER = "TradeEvents.wanderer";

    private final WandererTradesEvent event;

    public WandererTradesKubeEvent(WandererTradesEvent event) {
        this.event = event;
    }

    public ScriptTrade add(ItemStack price, ItemStack output) {
        ScriptTrade trade = new ScriptTrade(OWNER, price == null ? ItemStack.EMPTY : price, output == null ? ItemStack.EMPTY : output);

        if (price == null || price.isEmpty() || output == null || output.isEmpty()) {
            ConsoleJS.SERVER.error(OWNER + ": add() needs a price and an output item");
            return trade;
        }

        return trade.attach(event.getGenericTrades(), event.getRareTrades());
    }

    public WandererTradesKubeEvent removeAll() {
        event.getGenericTrades().clear();
        event.getRareTrades().clear();
        return this;
    }

    public WandererTradesKubeEvent removeAllGeneric() {
        event.getGenericTrades().clear();
        return this;
    }

    public WandererTradesKubeEvent removeAllRare() {
        event.getRareTrades().clear();
        return this;
    }

    public WandererTradesKubeEvent removeByOutput(ItemPredicate output) {
        TradeFilters.apply(event.getGenericTrades(), TradeFilters.Target.OUTPUT, output);
        TradeFilters.apply(event.getRareTrades(), TradeFilters.Target.OUTPUT, output);
        return this;
    }

    public WandererTradesKubeEvent removeByInput(ItemPredicate input) {
        TradeFilters.apply(event.getGenericTrades(), TradeFilters.Target.INPUT, input);
        TradeFilters.apply(event.getRareTrades(), TradeFilters.Target.INPUT, input);
        return this;
    }
}
