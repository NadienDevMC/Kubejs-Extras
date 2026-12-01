package nadiendev.kjsinfinityextras.compat.minecraft;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.item.ItemPredicate;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import java.util.ArrayList;
import java.util.List;

public class VillagerTradesKubeEvent implements KubeEvent {
    private final VillagerTradesEvent event;
    private final ResourceLocation profession;

    public VillagerTradesKubeEvent(VillagerTradesEvent event) {
        this.event = event;
        ResourceLocation key = BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType());
        this.profession = key != null ? key : ResourceLocation.withDefaultNamespace("none");
    }

    public ResourceLocation getProfession() {
        return profession;
    }

    public VillagerProfession getProfessionType() {
        return event.getType();
    }

    public ScriptTrade add(int level, ItemStack price, ItemStack output) {
        ScriptTrade trade = new ScriptTrade(owner(), price == null ? ItemStack.EMPTY : price, output == null ? ItemStack.EMPTY : output);
        List<VillagerTrades.ItemListing> list = level(level);

        if (list == null || price == null || price.isEmpty() || output == null || output.isEmpty()) {
            if (list != null) {
                ConsoleJS.SERVER.error(owner() + ": add() needs a price and an output item");
            }

            return trade;
        }

        return trade.attach(list, null);
    }

    public VillagerTradesKubeEvent removeAll() {
        event.getTrades().values().forEach(List::clear);
        return this;
    }

    public VillagerTradesKubeEvent removeAll(int level) {
        List<VillagerTrades.ItemListing> list = level(level);

        if (list != null) {
            list.clear();
        }

        return this;
    }

    public VillagerTradesKubeEvent removeByOutput(ItemPredicate output) {
        for (List<VillagerTrades.ItemListing> list : event.getTrades().values()) {
            TradeFilters.apply(list, TradeFilters.Target.OUTPUT, output);
        }

        return this;
    }

    public VillagerTradesKubeEvent removeByOutput(int level, ItemPredicate output) {
        List<VillagerTrades.ItemListing> list = level(level);

        if (list != null) {
            TradeFilters.apply(list, TradeFilters.Target.OUTPUT, output);
        }

        return this;
    }

    public VillagerTradesKubeEvent removeByInput(ItemPredicate input) {
        for (List<VillagerTrades.ItemListing> list : event.getTrades().values()) {
            TradeFilters.apply(list, TradeFilters.Target.INPUT, input);
        }

        return this;
    }

    public int count(int level) {
        List<VillagerTrades.ItemListing> list = level(level);
        return list == null ? 0 : list.size();
    }

    private List<VillagerTrades.ItemListing> level(int level) {
        if (level < 1 || level > 5) {
            ConsoleJS.SERVER.error(owner() + ": level must be 1 (novice) to 5 (master), got " + level);
            return null;
        }

        return event.getTrades().computeIfAbsent(level, l -> new ArrayList<>());
    }

    private String owner() {
        return "TradeEvents.villager('" + profession + "')";
    }
}
