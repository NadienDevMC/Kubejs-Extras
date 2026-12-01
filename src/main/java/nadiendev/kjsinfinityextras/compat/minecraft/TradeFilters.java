package nadiendev.kjsinfinityextras.compat.minecraft;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.ListIterator;
import java.util.function.Predicate;

final class TradeFilters {
    private TradeFilters() {
    }

    enum Target {
        OUTPUT,
        INPUT
    }

    static int apply(List<VillagerTrades.ItemListing> list, Target target, Predicate<ItemStack> predicate) {
        int removed = 0;
        ListIterator<VillagerTrades.ItemListing> it = list.listIterator();

        while (it.hasNext()) {
            VillagerTrades.ItemListing listing = it.next();

            if (listing instanceof ScriptTrade trade) {
                if (matches(trade, target, predicate)) {
                    it.remove();
                    removed++;
                }
            } else {
                it.set(new Filtered(listing, target, predicate));
            }
        }

        return removed;
    }

    private static boolean matches(ScriptTrade trade, Target target, Predicate<ItemStack> predicate) {
        if (target == Target.OUTPUT) {
            return predicate.test(trade.getOutput());
        }

        return predicate.test(trade.getPrice()) || !trade.getSecondPrice().isEmpty() && predicate.test(trade.getSecondPrice());
    }

    private record Filtered(VillagerTrades.ItemListing parent, Target target, Predicate<ItemStack> predicate) implements VillagerTrades.ItemListing {
        @Override
        @Nullable
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            MerchantOffer offer = parent.getOffer(trader, random);

            if (offer == null) {
                return null;
            }

            try {
                boolean match = target == Target.OUTPUT
                    ? predicate.test(offer.getResult())
                    : predicate.test(offer.getBaseCostA()) || !offer.getCostB().isEmpty() && predicate.test(offer.getCostB());
                return match ? null : offer;
            } catch (Exception ex) {
                return offer;
            }
        }
    }
}
