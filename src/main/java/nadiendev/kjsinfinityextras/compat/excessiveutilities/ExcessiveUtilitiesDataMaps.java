package nadiendev.kjsinfinityextras.compat.excessiveutilities;

import com.mojang.brigadier.StringReader;
import dev.aaronhowser.mods.excessive_utilities.datamap.InversionRitualEnemyWeight;
import dev.aaronhowser.mods.excessive_utilities.datamap.NetherLavaDunkConversion;
import dev.aaronhowser.mods.excessive_utilities.datamap.ReversingHoeConversion;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.kubejs.script.data.VirtualDataMapFile;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ExcessiveUtilitiesDataMaps {
    private ExcessiveUtilitiesDataMaps() {
    }

    public static final EventGroup GROUP = EventGroup.of("ExcessiveUtilitiesEvents");
    public static final TargetedEventHandler<String> REGISTRY = GROUP.startup("registry", () -> RegistryKubeEvent.class).requiredTarget(EventTargetType.STRING);

    public static final String REVERSING_HOE = "reversing_hoe_conversion";
    public static final String LAVA_DUNK = "nether_lava_dunk_conversion";
    public static final String ENEMY_WEIGHT = "inversion_ritual_enemy_weight";
    public static final List<String> CATEGORIES = List.of(REVERSING_HOE, LAVA_DUNK, ENEMY_WEIGHT);

    private record Entry(String target, String value) {
    }

    private static final List<Entry> HOE = new ArrayList<>();
    private static final List<Entry> DUNK = new ArrayList<>();
    private static final List<Entry> WEIGHT = new ArrayList<>();

    private static String checkTarget(String target) {
        String id = target.startsWith("#") ? target.substring(1) : target;
        ResourceLocation.parse(id);
        return target;
    }

    public static class RegistryKubeEvent implements KubeEvent {
        private final String target;

        public RegistryKubeEvent(String target) {
            this.target = target;
        }

        private List<Entry> list() {
            return switch (target) {
                case REVERSING_HOE -> HOE;
                case LAVA_DUNK -> DUNK;
                case ENEMY_WEIGHT -> WEIGHT;
                default -> throw new IllegalArgumentException("Unknown Excessive Utilities registry '" + target + "', expected one of " + CATEGORIES);
            };
        }

        public void add(String idOrTag, Object value) {
            String v = String.valueOf(value).trim();

            if (ENEMY_WEIGHT.equals(target)) {
                if (!(value instanceof Number) && !v.matches("[0-9.eE+-]+")) {
                    throw new IllegalArgumentException("Inversion ritual weight must be a number, got '" + value + "'");
                }

                v = String.valueOf(value instanceof Number n ? n.doubleValue() : Double.parseDouble(v));
            }

            list().add(new Entry(checkTarget(idOrTag), v));
        }

        public void remove(String idOrTag) {
            list().add(new Entry(checkTarget(idOrTag), null));
        }
    }

    @HideFromJS
    public static void postStartupEvents() {
        HOE.clear();
        DUNK.clear();
        WEIGHT.clear();

        for (String target : CATEGORIES) {
            try {
                if (REGISTRY.hasListeners(target)) {
                    REGISTRY.post(ScriptType.STARTUP, target, new RegistryKubeEvent(target));
                }
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run ExcessiveUtilitiesEvents.registry('{}')", target, ex);
            }
        }
    }

    @HideFromJS
    public static void generateData(KubeDataGenerator generator) {
        write(generator, ReversingHoeConversion.Companion.getDATA_MAP(), HOE, v -> new ReversingHoeConversion(parseState(v)));
        write(generator, NetherLavaDunkConversion.Companion.getDATA_MAP(), DUNK, v -> new NetherLavaDunkConversion(parseStack(v)));
        write(generator, InversionRitualEnemyWeight.Companion.getDATA_MAP(), WEIGHT, v -> new InversionRitualEnemyWeight(Double.parseDouble(v)));
    }

    private static BlockState parseState(String value) {
        try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), new StringReader(value), false).blockState();
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid block state '" + value + "': " + ex.getMessage(), ex);
        }
    }

    private static ItemStack parseStack(String value) {
        int count = 1;
        String id = value;
        int x = value.indexOf('x');

        if (x > 0 && value.substring(0, x).trim().matches("\\d+") && x + 1 < value.length() && value.charAt(x + 1) == ' ') {
            count = Integer.parseInt(value.substring(0, x).trim());
            id = value.substring(x + 1).trim();
        }

        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));

        if (item == Items.AIR) {
            throw new IllegalArgumentException("Unknown item '" + id + "'");
        }

        return new ItemStack(item, count);
    }

    private static <R, D> void write(KubeDataGenerator generator, DataMapType<R, D> type, List<Entry> entries, Function<String, D> parser) {
        if (entries.isEmpty()) {
            return;
        }

        generator.dataMap(type, file -> {
            for (Entry entry : entries) {
                apply(file, type, entry, parser);
            }
        });
    }

    private static <R, D> void apply(VirtualDataMapFile<R, D> file, DataMapType<R, D> type, Entry entry, Function<String, D> parser) {
        try {
            D value = entry.value == null ? null : parser.apply(entry.value);

            if (entry.target.startsWith("#")) {
                TagKey<R> tag = TagKey.create(type.registryKey(), ResourceLocation.parse(entry.target.substring(1)));

                if (value == null) {
                    file.removeTag(tag);
                } else {
                    file.addTag(tag, value);
                }
            } else {
                ResourceLocation id = ResourceLocation.parse(entry.target);
                Holder<R> holder = file.registry.getHolder(id).orElse(null);

                if (holder == null) {
                    KubeJSInfinityExtras.LOGGER.warn("[Excessive Utilities] Unknown {} '{}' in data map {}", type.registryKey().location(), id, type.id());
                } else if (value == null) {
                    file.remove(holder);
                } else {
                    file.add(holder, value);
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("[Excessive Utilities] Failed to apply data map entry '{}' to {}", entry.target, type.id(), ex);
        }
    }
}
