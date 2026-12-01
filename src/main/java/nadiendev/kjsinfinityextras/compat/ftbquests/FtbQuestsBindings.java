package nadiendev.kjsinfinityextras.compat.ftbquests;

import dev.architectury.networking.NetworkManager;
import dev.ftb.mods.ftbquests.net.OpenQuestBookMessage;
import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestObject;
import dev.ftb.mods.ftbquests.quest.QuestObjectBase;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.loot.LootCrate;
import dev.ftb.mods.ftbquests.quest.loot.RewardTable;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.ftb.mods.ftbquests.util.ProgressChange;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.Util;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

public final class FtbQuestsBindings {
    private FtbQuestsBindings() {
    }

    public static boolean claimReward(ServerPlayer player, Object rewardId) {
        return claimReward(player, rewardId, true);
    }

    public static boolean claimReward(ServerPlayer player, Object rewardId, boolean notify) {
        Reward reward = reward(rewardId, "claimReward");
        TeamData data = data(player);

        if (reward == null || data == null || !data.isRewardReadyToClaim(player.getUUID(), reward)) {
            return false;
        }

        data.claimReward(player, reward, notify);
        return data.isRewardClaimed(player.getUUID(), reward);
    }

    public static int claimAllRewards(ServerPlayer player) {
        return claimAllRewards(player, null);
    }

    public static int claimAllRewards(ServerPlayer player, @Nullable Object id) {
        TeamData data = data(player);
        ServerQuestFile file = file();

        if (data == null || file == null) {
            return 0;
        }

        List<Quest> quests = new ArrayList<>();

        if (id == null) {
            file.forAllQuests(quests::add);
        } else {
            QuestObjectBase object = file.getBase(file.getID(id));

            if (object instanceof Quest quest) {
                quests.add(quest);
            } else if (object instanceof Chapter chapter) {
                quests.addAll(chapter.getQuests());
            } else if (object instanceof BaseQuestFile f) {
                f.forAllQuests(quests::add);
            } else {
                ConsoleJS.SERVER.error("FTBQuestsExtras.claimAllRewards: '" + id + "' is not a quest, chapter or the quest file");
                return 0;
            }
        }

        int claimed = 0;

        for (Quest quest : quests) {
            if (!data.isCompleted(quest)) {
                continue;
            }

            for (Reward reward : quest.getRewards()) {
                if (!reward.getExcludeFromClaimAll() && data.isRewardReadyToClaim(player.getUUID(), reward)) {
                    data.claimReward(player, reward, true);

                    if (data.isRewardClaimed(player.getUUID(), reward)) {
                        claimed++;
                    }
                }
            }
        }

        return claimed;
    }

    public static boolean giveReward(ServerPlayer player, Object rewardId) {
        Reward reward = reward(rewardId, "giveReward");
        return reward != null && reward.tryClaim(player, true);
    }

    public static boolean isRewardClaimed(ServerPlayer player, Object rewardId) {
        Reward reward = reward(rewardId, "isRewardClaimed");
        TeamData data = data(player);
        return reward != null && data != null && data.isRewardClaimed(player.getUUID(), reward);
    }

    public static boolean isRewardReadyToClaim(ServerPlayer player, Object rewardId) {
        Reward reward = reward(rewardId, "isRewardReadyToClaim");
        TeamData data = data(player);
        return reward != null && data != null && data.isRewardReadyToClaim(player.getUUID(), reward);
    }

    public static boolean resetReward(ServerPlayer player, Object rewardId) {
        Reward reward = reward(rewardId, "resetReward");
        TeamData data = data(player);
        return reward != null && data != null && data.resetReward(player.getUUID(), reward);
    }

    public static boolean hasUnclaimedRewards(ServerPlayer player, Object id) {
        TeamData data = data(player);
        ServerQuestFile file = file();

        if (data == null || file == null) {
            return false;
        }

        QuestObject object = file.get(file.getID(id));
        return object != null && data.hasUnclaimedRewards(player.getUUID(), object);
    }

    public static boolean completeForTeam(String team, Object id) {
        return changeTeamProgress(team, id, false, "completeForTeam");
    }

    public static boolean resetForTeam(String team, Object id) {
        return changeTeamProgress(team, id, true, "resetForTeam");
    }

    public static boolean isCompletedForTeam(String team, Object id) {
        TeamData data = teamData(team, "isCompletedForTeam");
        ServerQuestFile file = file();

        if (data == null || file == null) {
            return false;
        }

        QuestObject object = file.get(file.getID(id));
        return object != null && data.isCompleted(object);
    }

    public static int getRelativeProgressForTeam(String team, Object id) {
        TeamData data = teamData(team, "getRelativeProgressForTeam");
        ServerQuestFile file = file();

        if (data == null || file == null) {
            return 0;
        }

        QuestObject object = file.get(file.getID(id));
        return object == null ? 0 : data.getRelativeProgress(object);
    }

    public static boolean areDependenciesComplete(ServerPlayer player, Object questId) {
        TeamData data = data(player);
        ServerQuestFile file = file();

        if (data == null || file == null) {
            return false;
        }

        Quest quest = file.getQuest(file.getID(questId));
        return quest != null && data.areDependenciesComplete(quest);
    }

    public static void openBook(ServerPlayer player) {
        NetworkManager.sendToPlayer(player, OpenQuestBookMessage.lastOpenedQuest());
    }

    public static void openBook(ServerPlayer player, Object id) {
        ServerQuestFile file = file();

        if (file == null) {
            return;
        }

        QuestObjectBase object = file.getBase(file.getID(id));

        if (object == null) {
            ConsoleJS.SERVER.error("FTBQuestsExtras.openBook: unknown quest object '" + id + "'");
            return;
        }

        NetworkManager.sendToPlayer(player, new OpenQuestBookMessage(object.id));
    }

    public static ItemStack lootCrate(String crateId) {
        ServerQuestFile file = file();
        LootCrate crate = file == null ? null : file.getLootCrate(crateId);

        if (crate == null) {
            ConsoleJS.SERVER.error("FTBQuestsExtras.lootCrate: unknown loot crate '" + crateId + "'");
            return ItemStack.EMPTY;
        }

        return crate.createStack();
    }

    public static List<String> getLootCrateIds() {
        ServerQuestFile file = file();
        List<String> ids = new ArrayList<>();

        if (file != null) {
            for (RewardTable table : file.getRewardTables()) {
                if (table.getLootCrate() != null) {
                    ids.add(table.getLootCrate().getStringID());
                }
            }
        }

        return ids;
    }

    public static List<String> getChapterIds() {
        ServerQuestFile file = file();
        return file == null ? List.of() : file.getAllChapters().stream().map(o -> o.getCodeString()).toList();
    }

    public static List<String> getQuestIds(Object chapterId) {
        ServerQuestFile file = file();
        QuestObjectBase object = file == null ? null : file.getBase(file.getID(chapterId));
        return object instanceof Chapter chapter ? chapter.getQuests().stream().map(o -> o.getCodeString()).toList() : List.of();
    }

    public static List<String> getTaskIds(Object questId) {
        ServerQuestFile file = file();
        Quest quest = file == null ? null : file.getQuest(file.getID(questId));
        return quest == null ? List.of() : quest.getTasks().stream().map(o -> o.getCodeString()).toList();
    }

    public static List<String> getRewardIds(Object questId) {
        ServerQuestFile file = file();
        Quest quest = file == null ? null : file.getQuest(file.getID(questId));
        return quest == null ? List.of() : quest.getRewards().stream().map(o -> o.getCodeString()).toList();
    }

    public static List<String> findByTag(String tag) {
        String t = tag.startsWith("#") ? tag.substring(1) : tag;
        List<String> ids = new ArrayList<>();
        forEachObject(object -> {
            if (object.hasTag(t)) {
                ids.add(object.getCodeString());
            }
        });
        return ids;
    }

    public static String getTitle(Object id) {
        ServerQuestFile file = file();
        QuestObjectBase object = file == null ? null : file.getBase(file.getID(id));
        return object == null ? "" : object.getTitle().getString();
    }

    public static String getObjectType(Object id) {
        ServerQuestFile file = file();
        QuestObjectBase object = file == null ? null : file.getBase(file.getID(id));
        return object == null ? "" : object.getObjectType().getId();
    }

    public static boolean exists(Object id) {
        ServerQuestFile file = file();
        return file != null && file.getBase(file.getID(id)) != null;
    }

    @Nullable
    private static ServerQuestFile file() {
        ServerQuestFile file = ServerQuestFile.INSTANCE;

        if (file == null) {
            ConsoleJS.SERVER.error("FTBQuestsExtras: the quest file is not loaded (only usable while a server is running)");
        }

        return file;
    }

    @Nullable
    private static TeamData data(ServerPlayer player) {
        ServerQuestFile file = file();
        return file == null ? null : file.getTeamData(player).orElse(null);
    }

    @Nullable
    private static Reward reward(Object id, String method) {
        ServerQuestFile file = file();

        if (file == null) {
            return null;
        }

        Reward reward = file.getReward(file.getID(id));

        if (reward == null) {
            ConsoleJS.SERVER.error("FTBQuestsExtras." + method + ": unknown reward '" + id + "'");
        }

        return reward;
    }

    @Nullable
    private static TeamData teamData(String team, String method) {
        ServerQuestFile file = file();

        if (file == null) {
            return null;
        }

        Optional<Team> found = Optional.empty();

        try {
            UUID uuid = UUID.fromString(team);
            found = FTBTeamsAPI.api().getManager().getTeamByID(uuid).or(() -> FTBTeamsAPI.api().getManager().getTeamForPlayerID(uuid));
        } catch (IllegalArgumentException ignored) {
        }

        if (found.isEmpty()) {
            found = FTBTeamsAPI.api().getManager().getTeamByName(team);
        }

        if (found.isEmpty()) {
            ConsoleJS.SERVER.error("FTBQuestsExtras." + method + ": unknown team '" + team + "'");
            return null;
        }

        return file.getOrCreateTeamData(found.get());
    }

    private static boolean changeTeamProgress(String team, Object id, boolean reset, String method) {
        TeamData data = teamData(team, method);
        ServerQuestFile file = file();

        if (data == null || file == null) {
            return false;
        }

        QuestObjectBase object = file.getBase(file.getID(id));

        if (object == null) {
            ConsoleJS.SERVER.error("FTBQuestsExtras." + method + ": unknown quest object '" + id + "'");
            return false;
        }

        ProgressChange change = new ProgressChange(object, Util.NIL_UUID).setReset(reset);
        object.forceProgressRaw(data, change);
        return true;
    }

    private static void forEachObject(Consumer<QuestObjectBase> consumer) {
        ServerQuestFile file = file();

        if (file == null) {
            return;
        }

        for (Chapter chapter : file.getAllChapters()) {
            consumer.accept(chapter);

            for (Quest quest : chapter.getQuests()) {
                consumer.accept(quest);
                quest.getTasks().forEach(consumer);
                quest.getRewards().forEach(consumer);
            }
        }
    }
}
