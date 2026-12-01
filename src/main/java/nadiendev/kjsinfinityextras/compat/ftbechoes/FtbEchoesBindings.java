package nadiendev.kjsinfinityextras.compat.ftbechoes;

import dev.ftb.mods.ftbechoes.FTBEchoes;
import dev.ftb.mods.ftbechoes.echo.Echo;
import dev.ftb.mods.ftbechoes.echo.EchoManager;
import dev.ftb.mods.ftbechoes.echo.EchoPage;
import dev.ftb.mods.ftbechoes.echo.progress.TeamProgress;
import dev.ftb.mods.ftbechoes.echo.progress.TeamProgressManager;
import dev.ftb.mods.ftbechoes.net.OpenEchoMessage;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class FtbEchoesBindings {
    private FtbEchoesBindings() {
    }

    public static List<String> getEchoIds() {
        EchoManager manager = manager();
        return manager == null ? List.of() : manager.getEchoes().stream().map(e -> e.id().toString()).sorted().toList();
    }

    public static boolean exists(ResourceLocation echoId) {
        EchoManager manager = manager();
        return manager != null && manager.isKnownEcho(echoId);
    }

    public static int getStageCount(ResourceLocation echoId) {
        return echo(echoId, "getStageCount").map(e -> e.stages().size()).orElse(0);
    }

    public static String getRequiredGameStage(ResourceLocation echoId, int stage) {
        return echo(echoId, "getRequiredGameStage")
            .filter(e -> stage >= 0 && stage < e.stages().size())
            .map(e -> e.stages().get(stage).requiredGameStage())
            .orElse("");
    }

    public static int getCurrentStage(ServerPlayer player, ResourceLocation echoId) {
        return progress(player).map(p -> p.getCurrentStage(echoId)).orElse(0);
    }

    public static boolean isStageCompleted(ServerPlayer player, ResourceLocation echoId, int stage) {
        return progress(player).map(p -> p.isStageCompleted(echoId, stage)).orElse(false);
    }

    public static boolean isCompleted(ServerPlayer player, ResourceLocation echoId) {
        int count = getStageCount(echoId);
        return count > 0 && getCurrentStage(player, echoId) >= count;
    }

    public static boolean setStage(ServerPlayer player, ResourceLocation echoId, int completedStages) {
        if (echo(echoId, "setStage").isEmpty()) {
            return false;
        }

        return TeamProgressManager.get(player.server).setStage(player, echoId, completedStages);
    }

    public static boolean reset(ServerPlayer player, ResourceLocation echoId) {
        return setStage(player, echoId, 0);
    }

    public static boolean tryCompleteStage(ServerPlayer player, ResourceLocation echoId) {
        Optional<Echo> echo = echo(echoId, "tryCompleteStage");
        Optional<Team> team = FTBTeamsAPI.api().getManager().getTeamForPlayer(player);

        if (echo.isEmpty() || team.isEmpty()) {
            return false;
        }

        int before = getCurrentStage(player, echoId);
        TeamProgressManager.get(player.server).tryCompleteStage(player, team.get(), echo.get());
        return getCurrentStage(player, echoId) > before;
    }

    public static boolean isRewardClaimed(ServerPlayer player, ResourceLocation echoId, int stage) {
        return progress(player).map(p -> p.isRewardClaimed(echoId, player, stage)).orElse(false);
    }

    public static boolean claimReward(ServerPlayer player, ResourceLocation echoId, int stage) {
        if (echo(echoId, "claimReward").isEmpty() || !isStageCompleted(player, echoId, stage)) {
            return false;
        }

        return TeamProgressManager.get(player.server).claimReward(player, echoId, stage);
    }

    public static boolean resetReward(ServerPlayer player, ResourceLocation echoId, int stage) {
        return TeamProgressManager.get(player.server).resetReward(player.getUUID(), echoId, stage);
    }

    public static boolean resetAllRewards(ServerPlayer player, ResourceLocation echoId) {
        return TeamProgressManager.get(player.server).resetAllRewards(player.getUUID(), echoId);
    }

    public static boolean resetShopStock(ServerPlayer player, ResourceLocation echoId) {
        return TeamProgressManager.get(player.server).resetShopStock(player, echoId);
    }

    public static void open(ServerPlayer player, ResourceLocation echoId) {
        if (echo(echoId, "open").isPresent()) {
            PacketDistributor.sendToPlayer(player, new OpenEchoMessage(echoId, Optional.empty()));
        }
    }

    public static void open(ServerPlayer player, ResourceLocation echoId, String page) {
        if (echo(echoId, "open").isEmpty()) {
            return;
        }

        EchoPage p = switch (page.toLowerCase(Locale.ROOT)) {
            case "lore" -> EchoPage.LORE;
            case "shop" -> EchoPage.SHOP;
            default -> null;
        };

        if (p == null) {
            ConsoleJS.SERVER.warn("FTBEchoesExtras.open: page must be 'lore' or 'shop' (got '" + page + "')");
        }

        PacketDistributor.sendToPlayer(player, new OpenEchoMessage(echoId, Optional.ofNullable(p)));
    }

    public static long getCurrency(ServerPlayer player) {
        return FTBEchoes.currencyProvider().getTotalCurrency(player);
    }

    public static void giveCurrency(ServerPlayer player, long amount) {
        if (amount > 0) {
            FTBEchoes.currencyProvider().giveCurrency(player, amount);
        }
    }

    public static boolean takeCurrency(ServerPlayer player, long amount) {
        return amount <= 0 || FTBEchoes.currencyProvider().takeCurrency(player, amount);
    }

    public static String getCurrencyProvider() {
        return FTBEchoes.currencyProvider().getName();
    }

    public static boolean hasGameStage(ServerPlayer player, String stage) {
        return FTBEchoes.stageProvider().has(player, stage);
    }

    public static void addGameStage(ServerPlayer player, String stage) {
        FTBEchoes.stageProvider().add(player, stage);
    }

    public static void removeGameStage(ServerPlayer player, String stage) {
        FTBEchoes.stageProvider().remove(player, stage);
    }

    public static String getStageProvider() {
        return FTBEchoes.stageProvider().getName();
    }

    @Nullable
    private static EchoManager manager() {
        EchoManager manager = EchoManager.getServerInstance();

        if (manager == null) {
            ConsoleJS.SERVER.error("FTBEchoesExtras: echoes are not loaded (only usable while a server is running)");
        }

        return manager;
    }

    private static Optional<Echo> echo(ResourceLocation id, String method) {
        EchoManager manager = manager();

        if (manager == null) {
            return Optional.empty();
        }

        Optional<Echo> echo = manager.getEcho(id);

        if (echo.isEmpty()) {
            ConsoleJS.SERVER.error("FTBEchoesExtras." + method + ": unknown echo '" + id + "'");
        }

        return echo;
    }

    private static Optional<TeamProgress> progress(ServerPlayer player) {
        return TeamProgressManager.get(player.server).getProgress(player);
    }
}
