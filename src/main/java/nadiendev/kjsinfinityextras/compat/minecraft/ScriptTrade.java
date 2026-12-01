package nadiendev.kjsinfinityextras.compat.minecraft;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ScriptTrade implements VillagerTrades.ItemListing {
    private final String owner;
    private final ItemStack price;
    private final ItemStack output;
    private ItemStack secondPrice = ItemStack.EMPTY;
    private int maxUses = 12;
    private int xp = 1;
    private float priceMultiplier = 0.05F;

    @Nullable
    private List<VillagerTrades.ItemListing> list;
    @Nullable
    private List<VillagerTrades.ItemListing> rareList;

    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();
    private final boolean unified;
    private final Set<ResourceLocation> professions = new LinkedHashSet<>();
    private boolean wanderingTrader;
    private boolean rareFlag;

    ScriptTrade(String owner, ItemStack price, ItemStack output) {
        this(owner, price, output, false);
    }

    ScriptTrade(String owner, ItemStack price, ItemStack output, boolean unified) {
        this.owner = owner;
        this.price = price.copy();
        this.output = output.copy();
        this.unified = unified;
    }

    public ScriptTrade profession(String... ids) {
        if (!unified) {
            ConsoleJS.SERVER.error(owner + ": profession() is only for TradeEvents.villager('villager', ...)");
            return this;
        }

        if (ids != null) {
            for (String id : ids) {
                ResourceLocation location = ResourceLocation.tryParse(id == null ? "" : id.trim());

                if (location == null || !BuiltInRegistries.VILLAGER_PROFESSION.containsKey(location)) {
                    if (WARNED.add(String.valueOf(id))) {
                        ConsoleJS.SERVER.warn(owner + ": unknown villager profession '" + id + "'");
                    }
                } else {
                    professions.add(location);
                }
            }
        }

        return this;
    }

    public ScriptTrade wanderingTrader(boolean wandering) {
        if (!unified) {
            ConsoleJS.SERVER.error(owner + ": wanderingTrader() is only for TradeEvents.villager('villager', ...)");
            return this;
        }

        this.wanderingTrader = wandering;
        return this;
    }

    @HideFromJS
    boolean isWanderingTrader() {
        return wanderingTrader;
    }

    @HideFromJS
    boolean isRare() {
        return rareFlag;
    }

    @HideFromJS
    boolean appliesTo(ResourceLocation profession) {
        return professions.isEmpty() || professions.contains(profession);
    }

    public ScriptTrade secondInput(ItemStack second) {
        if (second == null || second.isEmpty()) {
            ConsoleJS.SERVER.error(owner + ": secondInput() needs an item");
        } else {
            this.secondPrice = second.copy();
        }

        return this;
    }

    public ScriptTrade maxUses(int maxUses) {
        if (maxUses < 1) {
            ConsoleJS.SERVER.error(owner + ": maxUses must be 1 or more, got " + maxUses);
        } else {
            this.maxUses = maxUses;
        }

        return this;
    }

    public ScriptTrade xp(int xp) {
        if (xp < 0) {
            ConsoleJS.SERVER.error(owner + ": xp must be 0 or more, got " + xp);
        } else {
            this.xp = xp;
        }

        return this;
    }

    public ScriptTrade priceMultiplier(float multiplier) {
        if (multiplier < 0) {
            ConsoleJS.SERVER.error(owner + ": priceMultiplier must be 0 or more, got " + multiplier);
        } else {
            this.priceMultiplier = multiplier;
        }

        return this;
    }

    public ScriptTrade rare() {
        if (unified) {
            this.rareFlag = true;
            return this;
        }

        if (rareList == null || list == null) {
            ConsoleJS.SERVER.error(owner + ": rare() only exists for wandering trader trades");
            return this;
        }

        if (list.remove(this)) {
            rareList.add(this);
        }

        return this;
    }

    @HideFromJS
    ScriptTrade attach(List<VillagerTrades.ItemListing> list, @Nullable List<VillagerTrades.ItemListing> rareList) {
        this.list = list;
        this.rareList = rareList;
        list.add(this);
        return this;
    }

    @HideFromJS
    public ItemStack getPrice() {
        return price;
    }

    @HideFromJS
    public ItemStack getSecondPrice() {
        return secondPrice;
    }

    @HideFromJS
    public ItemStack getOutput() {
        return output;
    }

    @Override
    @Nullable
    public MerchantOffer getOffer(Entity trader, RandomSource random) {
        Optional<ItemCost> second = secondPrice.isEmpty() ? Optional.empty() : Optional.of(cost(secondPrice));
        return new MerchantOffer(cost(price), second, output.copy(), maxUses, xp, priceMultiplier);
    }

    private static ItemCost cost(ItemStack stack) {
        DataComponentPredicate components = stack.getComponentsPatch().isEmpty() ? DataComponentPredicate.EMPTY : DataComponentPredicate.allOf(stack.getComponents());
        return new ItemCost(stack.getItemHolder(), stack.getCount(), components, stack.copy());
    }
}
