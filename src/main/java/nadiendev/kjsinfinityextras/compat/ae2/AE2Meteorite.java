package nadiendev.kjsinfinityextras.compat.ae2;

import appeng.core.definitions.AEBlocks;
import appeng.worldgen.meteorite.MeteoriteStructure;
import appeng.worldgen.meteorite.MeteoriteStructurePiece;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.kubejs.util.RegistryAccessContainer;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class AE2Meteorite {
    public static final ResourceLocation CUBE_LOOT_TABLE = ResourceLocation.fromNamespaceAndPath("ae2", "blocks/mysterious_cube");
    public static final ResourceLocation CHEST_LOOT_TABLE = ResourceLocation.fromNamespaceAndPath(KubeJSInfinityExtras.MOD_ID, "chests/ae2_meteorite");

    private record Pending(ResourceKey<Level> dimension, BlockPos pos) {
    }

    @Nullable
    private static volatile AE2MeteoriteKubeEvent settings;
    private static final Queue<Pending> PENDING = new ConcurrentLinkedQueue<>();
    private static boolean listenersRegistered = false;

    private AE2Meteorite() {
    }

    public static synchronized void registerListeners() {
        if (listenersRegistered) {
            return;
        }

        listenersRegistered = true;
        NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, AE2Meteorite::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, AE2Meteorite::onServerTick);
    }

    public static void generateData(KubeDataGenerator generator) {
        settings = null;

        if (!AE2Events.METEORITE.hasListeners()) {
            return;
        }

        AE2MeteoriteKubeEvent event = new AE2MeteoriteKubeEvent();

        try {
            AE2Events.METEORITE.post(ScriptType.SERVER, event);
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to run AE2Events.meteorite", ex);
            return;
        }

        settings = event;

        try {
            generator.json(CUBE_LOOT_TABLE.withPrefix("loot_table/"), lootTable(event, false));

            if (event.container != null && event.chestLootTable == null) {
                generator.json(CHEST_LOOT_TABLE.withPrefix("loot_table/"), lootTable(event, true));
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to generate the AE2 meteorite loot tables", ex);
        }

        if (!event.dimensions.isEmpty()) {
            try {
                generator.json(ResourceLocation.fromNamespaceAndPath("ae2", "tags/worldgen/biome/has_meteorites"), biomeTag(event.dimensions));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate the AE2 meteorite dimensions", ex);
            }
        }
    }

    @Nullable
    public static AE2MeteoriteKubeEvent settings() {
        return settings;
    }

    private static JsonObject biomeTag(Set<String> values) {
        Set<String> ids = new LinkedHashSet<>();

        for (String value : values) {
            if (value.startsWith("#")) {
                ids.add(value);
                continue;
            }

            ResourceLocation id = ResourceLocation.tryParse(value);

            if (id == null) {
                ConsoleJS.SERVER.error("AE2Events.meteorite: meteor_dimension('" + value + "') is not a valid id");
                continue;
            }

            switch (id.toString()) {
                case "minecraft:overworld" -> ids.add("#minecraft:is_overworld");
                case "minecraft:the_nether" -> ids.add("#minecraft:is_nether");
                case "minecraft:the_end" -> ids.add("#minecraft:is_end");
                default -> {
                    Set<String> biomes = dimensionBiomes(id);

                    if (biomes == null) {
                        ids.add(id.toString());
                    } else if (biomes.isEmpty()) {
                        ConsoleJS.SERVER.warn("AE2Events.meteorite: dimension '" + id + "' has no biomes");
                    } else {
                        ids.addAll(biomes);
                    }
                }
            }
        }

        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        JsonArray array = new JsonArray();

        for (String id : ids) {
            JsonObject entry = new JsonObject();
            entry.addProperty("id", id);
            entry.addProperty("required", false);
            array.add(entry);
        }

        tag.add("values", array);
        return tag;
    }

    @Nullable
    private static Set<String> dimensionBiomes(ResourceLocation dimension) {
        try {
            RegistryAccessContainer container = RegistryAccessContainer.current;

            if (container == null) {
                return null;
            }

            var stems = container.access().registry(Registries.LEVEL_STEM).orElse(null);
            var stem = stems == null ? null : stems.get(dimension);

            if (stem == null) {
                return null;
            }

            Set<String> biomes = new LinkedHashSet<>();
            stem.generator().getBiomeSource().possibleBiomes().forEach(holder -> holder.unwrapKey().ifPresent(key -> biomes.add(key.location().toString())));
            return biomes;
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.warn("Could not read the biomes of dimension {}", dimension, ex);
            return null;
        }
    }

    private static JsonObject lootTable(AE2MeteoriteKubeEvent event, boolean chest) {
        boolean silk = !chest && event.silkTouch;
        JsonArray pools = new JsonArray();

        if (silk) {
            JsonObject pool = pool(1, 1);
            JsonObject cube = new JsonObject();
            cube.addProperty("type", "minecraft:item");
            cube.addProperty("name", "ae2:mysterious_cube");
            pool.getAsJsonArray("entries").add(cube);
            pool.getAsJsonArray("conditions").add(silkTouch());
            pools.add(pool);
        }

        JsonObject weighted = pool(event.rollsMin, event.rollsMax);

        for (AE2MeteoriteKubeEvent.Entry entry : event.entries) {
            if (entry.weight > 0) {
                weighted.getAsJsonArray("entries").add(entry(entry));
                continue;
            }

            JsonObject pool = pool(1, 1);
            pool.getAsJsonArray("entries").add(entry(entry));
            JsonArray conditions = pool.getAsJsonArray("conditions");

            if (silk) {
                conditions.add(inverted(silkTouch()));
            }

            if (!chest) {
                conditions.add(condition("minecraft:survives_explosion"));
            }

            pools.add(pool);
        }

        if (!weighted.getAsJsonArray("entries").isEmpty() && event.rollsMax > 0) {
            if (silk) {
                weighted.getAsJsonArray("conditions").add(inverted(silkTouch()));
            }

            if (!chest) {
                weighted.getAsJsonArray("conditions").add(condition("minecraft:survives_explosion"));
            }

            pools.add(weighted);
        }

        JsonObject table = new JsonObject();
        table.addProperty("type", chest ? "minecraft:chest" : "minecraft:block");
        table.add("pools", pools);
        table.addProperty("random_sequence", (chest ? CHEST_LOOT_TABLE : CUBE_LOOT_TABLE).toString());
        return table;
    }

    private static JsonObject pool(int min, int max) {
        JsonObject pool = new JsonObject();
        pool.add("rolls", number(min, max));
        pool.addProperty("bonus_rolls", 0F);
        pool.add("entries", new JsonArray());
        pool.add("conditions", new JsonArray());
        return pool;
    }

    private static JsonObject entry(AE2MeteoriteKubeEvent.Entry entry) {
        JsonObject json = new JsonObject();
        json.addProperty("type", entry.tag ? "minecraft:tag" : "minecraft:item");
        json.addProperty("name", entry.name);

        if (entry.tag) {
            json.addProperty("expand", entry.expand);
        }

        if (entry.weight > 0) {
            json.addProperty("weight", entry.weight);
        }

        JsonArray conditions = new JsonArray();

        if (entry.chance < 1F) {
            JsonObject chance = condition("minecraft:random_chance");
            chance.addProperty("chance", entry.chance);
            conditions.add(chance);
        }

        if (!conditions.isEmpty()) {
            json.add("conditions", conditions);
        }

        if (entry.min != 1 || entry.max != 1) {
            JsonObject count = new JsonObject();
            count.addProperty("function", "minecraft:set_count");
            count.add("count", number(entry.min, entry.max));
            JsonArray functions = new JsonArray();
            functions.add(count);
            json.add("functions", functions);
        }

        return json;
    }

    private static JsonElement number(int min, int max) {
        if (min == max) {
            return new JsonPrimitive((float) min);
        }

        JsonObject uniform = new JsonObject();
        uniform.addProperty("type", "minecraft:uniform");
        uniform.addProperty("min", (float) min);
        uniform.addProperty("max", (float) max);
        return uniform;
    }

    private static JsonObject condition(String type) {
        JsonObject json = new JsonObject();
        json.addProperty("condition", type);
        return json;
    }

    private static JsonObject inverted(JsonObject term) {
        JsonObject json = condition("minecraft:inverted");
        json.add("term", term);
        return json;
    }

    private static JsonObject silkTouch() {
        JsonObject levels = new JsonObject();
        levels.addProperty("min", 1);
        JsonObject enchantment = new JsonObject();
        enchantment.addProperty("enchantments", "minecraft:silk_touch");
        enchantment.add("levels", levels);
        JsonArray enchantments = new JsonArray();
        enchantments.add(enchantment);
        JsonObject predicates = new JsonObject();
        predicates.add("minecraft:enchantments", enchantments);
        JsonObject predicate = new JsonObject();
        predicate.add("predicates", predicates);
        JsonObject json = condition("minecraft:match_tool");
        json.add("predicate", predicate);
        return json;
    }

    private static void onChunkLoad(ChunkEvent.Load event) {
        AE2MeteoriteKubeEvent current = settings;

        if (current == null || current.container == null || !event.isNewChunk()
                || !(event.getLevel() instanceof ServerLevel level) || !(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }

        try {
            for (StructureStart start : chunk.getAllStarts().values()) {
                if (!start.isValid() || !(start.getStructure() instanceof MeteoriteStructure)) {
                    continue;
                }

                for (StructurePiece piece : start.getPieces()) {
                    if (piece instanceof MeteoriteStructurePiece meteorite) {
                        BlockPos center = meteorite.getSettings().getPos();

                        if (chunk.getPos().equals(new ChunkPos(center))) {
                            PENDING.add(new Pending(level.dimension(), center.immutable()));
                        }
                    }
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to scan a chunk for AE2 meteorites", ex);
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) {
            return;
        }

        MinecraftServer server = event.getServer();
        AE2MeteoriteKubeEvent current = settings;
        Pending pending;

        while ((pending = PENDING.poll()) != null) {
            if (current == null || current.container == null) {
                continue;
            }

            ServerLevel level = server.getLevel(pending.dimension());

            if (level == null || !level.isLoaded(pending.pos())) {
                continue;
            }

            try {
                replaceCube(level, pending.pos(), current);
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to replace the AE2 meteorite cube at {}", pending.pos(), ex);
            }
        }
    }

    private static void replaceCube(ServerLevel level, BlockPos pos, AE2MeteoriteKubeEvent current) {
        if (!level.getBlockState(pos).is(AEBlocks.MYSTERIOUS_CUBE.block())) {
            return;
        }

        Block block = BuiltInRegistries.BLOCK.get(current.container);
        level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
        BlockEntity be = level.getBlockEntity(pos);
        ResourceKey<LootTable> lootKey = ResourceKey.create(Registries.LOOT_TABLE,
                current.chestLootTable != null ? current.chestLootTable : CHEST_LOOT_TABLE);
        Component name = current.langKey != null ? Component.translatable(current.langKey)
                : current.displayName != null ? Component.literal(current.displayName) : null;

        if (be == null) {
            ConsoleJS.SERVER.warn("AE2Events.meteorite: container '" + current.container + "' has no inventory, the meteorite at "
                    + pos.toShortString() + " got an empty block");
            return;
        }

        if (name != null) {
            be.applyComponents(DataComponentMap.builder().set(DataComponents.CUSTOM_NAME, name).build(), DataComponentPatch.EMPTY);
        }

        if (be instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(lootKey, level.getRandom().nextLong());
            be.setChanged();
            return;
        }

        LootTable table = level.getServer().reloadableRegistries().getLootTable(lootKey);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .create(LootContextParamSets.CHEST);
        int lost = 0;

        for (ItemStack stack : table.getRandomItems(params)) {
            ItemStack rest = insert(level, pos, be, stack);
            lost += rest.isEmpty() ? 0 : 1;
        }

        if (lost > 0) {
            ConsoleJS.SERVER.warn("AE2Events.meteorite: " + lost + " stack(s) did not fit in the container at " + pos.toShortString());
        }

        be.setChanged();
    }

    private static ItemStack insert(ServerLevel level, BlockPos pos, BlockEntity be, ItemStack stack) {
        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);

        if (handler != null) {
            return ItemHandlerHelper.insertItemStacked(handler, stack, false);
        }

        if (be instanceof Container container) {
            for (int i = 0; i < container.getContainerSize() && !stack.isEmpty(); i++) {
                if (container.getItem(i).isEmpty() && container.canPlaceItem(i, stack)) {
                    container.setItem(i, stack);
                    return ItemStack.EMPTY;
                }
            }
        }

        return stack;
    }
}
