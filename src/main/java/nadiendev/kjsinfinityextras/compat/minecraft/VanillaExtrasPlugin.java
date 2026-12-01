package nadiendev.kjsinfinityextras.compat.minecraft;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.ArrayList;

public class VanillaExtrasPlugin implements KubeJSPlugin {
    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(TradeEvents.GROUP);
        registry.register(PortalEvents.GROUP);
    }

    @Override
    public void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, VillagerTradesEvent.class, VanillaExtrasPlugin::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, WandererTradesEvent.class, VanillaExtrasPlugin::onWandererTrades);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, PlayerInteractEvent.RightClickBlock.class, NetherPortalRules::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(BlockEvent.PortalSpawnEvent.class, NetherPortalRules::onPortalSpawn);
    }

    @Override
    public void afterScriptsLoaded(ScriptManager manager) {
        if (manager.scriptType != ScriptType.STARTUP) {
            return;
        }

        NetherPortalRules rules = new NetherPortalRules();

        try {
            if (PortalEvents.NETHER.hasListeners()) {
                PortalEvents.NETHER.post(ScriptType.STARTUP, new NetherPortalKubeEvent(rules));
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to run PortalEvents.nether startup scripts", ex);
        }

        NetherPortalRules.set(rules);
    }

    private static void onVillagerTrades(VillagerTradesEvent event) {
        try {
            VillagerTradesKubeEvent kubeEvent = new VillagerTradesKubeEvent(event);

            if (TradeEvents.VILLAGER.hasListeners(kubeEvent.getProfession())) {
                TradeEvents.VILLAGER.post(ScriptType.SERVER, kubeEvent.getProfession(), kubeEvent);
            }

            AllTradesKubeEvent all = postAllTrades(false);

            if (all != null) {
                for (int i = 0; i < all.trades().size(); i++) {
                    ScriptTrade trade = all.trades().get(i);

                    if (!trade.isWanderingTrader() && trade.appliesTo(kubeEvent.getProfession())) {
                        event.getTrades().computeIfAbsent(all.level(i), l -> new ArrayList<>()).add(trade);
                    }
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to run TradeEvents.villager scripts", ex);
        }
    }

    private static void onWandererTrades(WandererTradesEvent event) {
        try {
            if (TradeEvents.WANDERER.hasListeners()) {
                TradeEvents.WANDERER.post(ScriptType.SERVER, new WandererTradesKubeEvent(event));
            }

            AllTradesKubeEvent all = postAllTrades(true);

            if (all != null) {
                for (ScriptTrade trade : all.trades()) {
                    if (trade.isWanderingTrader()) {
                        (trade.isRare() ? event.getRareTrades() : event.getGenericTrades()).add(trade);
                    }
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to run TradeEvents.wanderer scripts", ex);
        }
    }

    private static final ResourceLocation ALL_TRADES = ResourceLocation.withDefaultNamespace("villager");

    private static AllTradesKubeEvent postAllTrades(boolean reportErrors) {
        if (!TradeEvents.VILLAGER.hasListeners(ALL_TRADES)) {
            return null;
        }

        AllTradesKubeEvent all = new AllTradesKubeEvent(reportErrors);
        TradeEvents.VILLAGER.post(ScriptType.SERVER, ALL_TRADES, all);
        return all;
    }
}
