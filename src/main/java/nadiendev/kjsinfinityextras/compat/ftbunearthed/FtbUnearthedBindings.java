package nadiendev.kjsinfinityextras.compat.ftbunearthed;

import dev.ftb.mods.ftbunearthed.item.WorkerToken;
import dev.ftb.mods.ftbunearthed.util.MiscUtil;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class FtbUnearthedBindings {
    private FtbUnearthedBindings() {
    }

    public static int getLevel(Player player) {
        return MiscUtil.getPlayerUneatherLevel(player);
    }

    public static void setLevel(Player player, int level) {
        MiscUtil.setPlayerUneartherLevel(player, Math.clamp(level, 1, 5));
    }

    public static void addLevel(Player player, int amount) {
        setLevel(player, getLevel(player) + amount);
    }

    public static ItemStack workerToken(String profession) {
        return workerToken(profession, null, 0);
    }

    public static ItemStack workerToken(String profession, @Nullable String type) {
        return workerToken(profession, type, 0);
    }

    public static ItemStack workerToken(String profession, @Nullable String type, int level) {
        Optional<VillagerProfession> prof = parse(profession).flatMap(BuiltInRegistries.VILLAGER_PROFESSION::getOptional);

        if (prof.isEmpty()) {
            ConsoleJS.SERVER.error("FTBUnearthedExtras.workerToken: unknown villager profession '" + profession + "'");
            return ItemStack.EMPTY;
        }

        Optional<VillagerType> villagerType = Optional.empty();

        if (type != null && !type.isEmpty()) {
            villagerType = parse(type).flatMap(BuiltInRegistries.VILLAGER_TYPE::getOptional);

            if (villagerType.isEmpty()) {
                ConsoleJS.SERVER.warn("FTBUnearthedExtras.workerToken: unknown villager type '" + type + "', ignoring it");
            }
        }

        Optional<Integer> lvl = level > 0 ? Optional.of(Math.clamp(level, 1, 5)) : Optional.empty();
        return WorkerToken.createWithData(new WorkerToken.WorkerData(prof.get(), villagerType, lvl, false));
    }

    public static String getWorkerProfession(ItemStack stack) {
        return BuiltInRegistries.VILLAGER_PROFESSION.getKey(WorkerToken.getWorkerData(stack).profession()).toString();
    }

    @Nullable
    public static String getWorkerType(ItemStack stack) {
        return WorkerToken.getWorkerData(stack).type().map(t -> BuiltInRegistries.VILLAGER_TYPE.getKey(t).toString()).orElse(null);
    }

    public static int getWorkerLevel(ItemStack stack) {
        return WorkerToken.getWorkerData(stack).getVillagerLevel();
    }

    public static int getWorkerXpProgress(ItemStack stack) {
        return WorkerToken.getXPProgress(stack);
    }

    public static boolean addWorkerXp(ItemStack stack, int amount) {
        return WorkerToken.addWorkerXP(stack, amount);
    }

    private static Optional<ResourceLocation> parse(String id) {
        return Optional.ofNullable(ResourceLocation.tryParse(id));
    }
}
