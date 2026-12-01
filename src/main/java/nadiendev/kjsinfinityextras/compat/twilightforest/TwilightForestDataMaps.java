package nadiendev.kjsinfinityextras.compat.twilightforest;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public final class TwilightForestDataMaps {
    private TwilightForestDataMaps() {
    }

    public static final EventGroup GROUP = EventGroup.of("TwilightForestEvents");
    public static final EventHandler CRUMBLE_HORN = GROUP.server("crumbleHorn", () -> CrumbleHornKubeEvent.class);
    public static final EventHandler TRANSFORMATION_POWDER = GROUP.server("transformationPowder", () -> EntityTransformKubeEvent.class);
    public static final EventHandler OMINOUS_FIRE = GROUP.server("ominousFire", () -> EntityTransformKubeEvent.class);
    public static final EventHandler ORE_MAP_COLOR = GROUP.server("oreMapColor", () -> OreMapColorKubeEvent.class);
    public static final EventHandler MAGIC_MAP_COLOR = GROUP.server("magicMapColor", () -> MagicMapColorKubeEvent.class);

    public static class DataMapEdits {
        private final String name;
        private final Registry<?> registry;
        final Map<String, JsonObject> values = new LinkedHashMap<>();
        final Set<String> removals = new LinkedHashSet<>();

        DataMapEdits(String name, Registry<?> registry) {
            this.name = name;
            this.registry = registry;
        }

        String target(Object raw) {
            String text = raw == null ? "" : String.valueOf(raw).trim();

            try {
                if (text.startsWith("#")) {
                    return "#" + ResourceLocation.parse(text.substring(1));
                }

                ResourceLocation id = ResourceLocation.parse(text);

                if (registry != null && !registry.containsKey(id)) {
                    throw new IllegalArgumentException("unknown id");
                }

                return id.toString();
            } catch (Exception ex) {
                error("invalid target '" + text + "': " + ex.getMessage());
                return null;
            }
        }

        void put(String target, JsonObject value) {
            if (target != null && value != null) {
                removals.remove(target);
                values.put(target, value);
            }
        }

        void remove(Object raw) {
            String target = target(raw);

            if (target != null) {
                values.remove(target);
                removals.add(target);
            }
        }

        void error(String message) {
            ConsoleJS.SERVER.error("[Twilight Forest] TwilightForestEvents." + name + ": " + message);
        }

        JsonObject toJson() {
            JsonObject json = new JsonObject();
            JsonObject valuesJson = new JsonObject();
            values.forEach(valuesJson::add);
            json.add("values", valuesJson);

            if (!removals.isEmpty()) {
                JsonArray remove = new JsonArray();
                removals.forEach(remove::add);
                json.add("remove", remove);
            }

            return json;
        }
    }

    public static abstract class EditsKubeEvent implements KubeEvent {
        protected final DataMapEdits edits;

        protected EditsKubeEvent(DataMapEdits edits) {
            this.edits = edits;
        }

        public void remove(Object idOrTag) {
            edits.remove(idOrTag);
        }
    }

    public static class CrumbleHornKubeEvent extends EditsKubeEvent {
        CrumbleHornKubeEvent(DataMapEdits edits) {
            super(edits);
        }

        public void add(Object blockOrTag, Object result, double chance) {
            String target = edits.target(blockOrTag);
            String to = blockId(edits, result);

            if (chance < 0 || chance > 1) {
                edits.error("chance must be between 0 and 1, got " + chance);
                return;
            }

            if (target != null && to != null) {
                JsonObject json = new JsonObject();
                json.addProperty("crumble_to", to);
                json.addProperty("crumble_chance", (float) chance);
                edits.put(target, json);
            }
        }

        public void add(Object blockOrTag, Object result) {
            add(blockOrTag, result, 0.2);
        }
    }

    public static class EntityTransformKubeEvent extends EditsKubeEvent {
        EntityTransformKubeEvent(DataMapEdits edits) {
            super(edits);
        }

        public void add(Object entityOrTag, Object result) {
            String target = edits.target(entityOrTag);
            String to = null;

            try {
                ResourceLocation id = ResourceLocation.parse(String.valueOf(result).trim());

                if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                    throw new IllegalArgumentException("unknown entity type");
                }

                to = id.toString();
            } catch (Exception ex) {
                edits.error("invalid result '" + result + "': " + ex.getMessage());
            }

            if (target != null && to != null) {
                JsonObject json = new JsonObject();
                json.addProperty("transform_to", to);
                edits.put(target, json);
            }
        }

        public void addReversible(Object a, Object b) {
            add(a, b);
            add(b, a);
        }
    }

    public static class OreMapColorKubeEvent extends EditsKubeEvent {
        OreMapColorKubeEvent(DataMapEdits edits) {
            super(edits);
        }

        public void add(Object blockOrTag, Object color) {
            String target = edits.target(blockOrTag);
            JsonObject mapColor = mapColor(edits, color);

            if (target != null && mapColor != null) {
                JsonObject json = new JsonObject();
                json.add("map_color", mapColor);
                edits.put(target, json);
            }
        }
    }

    public static class MagicMapColorKubeEvent extends EditsKubeEvent {
        MagicMapColorKubeEvent(DataMapEdits edits) {
            super(edits);
        }

        public void add(Object biomeOrTag, Object color, int brightness) {
            String target = edits.target(biomeOrTag);
            JsonObject mapColor = mapColor(edits, color);

            if (brightness < 0 || brightness > 3) {
                edits.error("brightness must be between 0 and 3, got " + brightness);
                return;
            }

            if (target != null && mapColor != null) {
                JsonObject json = new JsonObject();
                json.add("map_color", mapColor);
                json.addProperty("brightness", brightness);
                edits.put(target, json);
            }
        }

        public void add(Object biomeOrTag, Object color) {
            add(biomeOrTag, color, 1);
        }
    }

    private static String blockId(DataMapEdits edits, Object raw) {
        try {
            ResourceLocation id = ResourceLocation.parse(String.valueOf(raw).trim());

            if (!BuiltInRegistries.BLOCK.containsKey(id)) {
                throw new IllegalArgumentException("unknown block");
            }

            return id.toString();
        } catch (Exception ex) {
            edits.error("invalid block '" + raw + "': " + ex.getMessage());
            return null;
        }
    }

    private static JsonObject mapColor(DataMapEdits edits, Object raw) {
        MapColor color = null;

        if (raw instanceof Number n) {
            int id = n.intValue();

            if (id > 0 && id <= 63 && MapColor.byId(id) != MapColor.NONE) {
                color = MapColor.byId(id);
            }
        } else if (raw != null) {
            String text = String.valueOf(raw).trim();

            if (text.matches("\\d+")) {
                return mapColor(edits, Integer.parseInt(text));
            }

            String id = blockId(edits, text);

            if (id != null) {
                Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
                color = block.defaultMapColor();
            }
        }

        if (color == null || color == MapColor.NONE) {
            edits.error("invalid map color '" + raw + "' (expected a map color id 1-63 or a block id with a map color)");
            return null;
        }

        JsonObject json = new JsonObject();
        json.addProperty("id", color.id);
        json.addProperty("color", color.col);
        return json;
    }

    private interface EventFactory {
        KubeEvent create(DataMapEdits edits);
    }

    private static void run(KubeDataGenerator generator, EventHandler handler, String eventName, String mapId, String registryPath,
                            Supplier<Registry<?>> registry, EventFactory factory) {
        if (!handler.hasListeners()) {
            return;
        }

        DataMapEdits edits = new DataMapEdits(eventName, registry.get());

        try {
            handler.post(ScriptType.SERVER, factory.create(edits));
        } catch (Exception ex) {
            ConsoleJS.SERVER.error("[Twilight Forest] TwilightForestEvents." + eventName + " failed: " + ex.getMessage());
        }

        if (edits.values.isEmpty() && edits.removals.isEmpty()) {
            return;
        }

        generator.json(ResourceLocation.fromNamespaceAndPath(TwilightForestPlugin.MOD_ID, "data_maps/" + registryPath + "/" + mapId), edits.toJson());
    }

    @HideFromJS
    public static void generateData(KubeDataGenerator generator) {
        run(generator, CRUMBLE_HORN, "crumbleHorn", "crumble_horn", "block", () -> BuiltInRegistries.BLOCK, CrumbleHornKubeEvent::new);
        run(generator, TRANSFORMATION_POWDER, "transformationPowder", "transformation_powder", "entity_type", () -> BuiltInRegistries.ENTITY_TYPE, EntityTransformKubeEvent::new);
        run(generator, OMINOUS_FIRE, "ominousFire", "ominous_fire", "entity_type", () -> BuiltInRegistries.ENTITY_TYPE, EntityTransformKubeEvent::new);
        run(generator, ORE_MAP_COLOR, "oreMapColor", "ore_map_color", "block", () -> BuiltInRegistries.BLOCK, OreMapColorKubeEvent::new);

        run(generator, MAGIC_MAP_COLOR, "magicMapColor", "magic_map_color", "worldgen/biome", () -> null, MagicMapColorKubeEvent::new);
    }
}
