package nadiendev.kjsinfinityextras.compat.justdynathings;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JustDynaThingsRegistryKubeEvent implements KubeEvent {
    @HideFromJS
    public enum Category {
        THERMO_HEAT_SOURCES("thermo_heat_sources", "block/thermo_heat_sources", "heatEfficiency", 1.0, false, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY),
        THERMO_COOLANTS("thermo_coolants", "fluid/thermo_coolants", "coolantEfficiency", 1.0, false, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY),
        FERRICORE_REPAIR("ferricore_repair", "item/anvils/ferricore_repair", "durability", 64, true, Integer.MIN_VALUE, Integer.MAX_VALUE),
        BLAZEGOLD_REPAIR("blazegold_repair", "fluid/anvils/blazegold_repair", "efficiency", 1.0, false, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY),
        ECLIPSEALLOY_REPAIR("eclipsealloy_repair", "fluid/anvils/eclipsealloy_repair", "percentuage", 10.0, false, 0, 99);

        final String name;
        final String path;
        final String field;
        final double defaultValue;
        final boolean integer;
        final double min;
        final double max;

        Category(String name, String path, String field, double defaultValue, boolean integer, double min, double max) {
            this.name = name;
            this.path = path;
            this.field = field;
            this.defaultValue = defaultValue;
            this.integer = integer;
            this.min = min;
            this.max = max;
        }

        JsonObject json(double value) {
            JsonObject json = new JsonObject();

            if (integer) {
                json.addProperty(field, (int) value);
            } else {
                json.addProperty(field, (float) value);
            }

            return json;
        }
    }

    public static final List<String> CATEGORIES = List.of(
        Category.THERMO_HEAT_SOURCES.name, Category.THERMO_COOLANTS.name, Category.FERRICORE_REPAIR.name,
        Category.BLAZEGOLD_REPAIR.name, Category.ECLIPSEALLOY_REPAIR.name);

    @HideFromJS
    public static final class Data {
        final Map<Category, Map<String, Entry>> values = new LinkedHashMap<>();
        final Map<Category, List<String>> removed = new LinkedHashMap<>();

        public void generate(KubeDataGenerator generator) {
            for (Category category : Category.values()) {
                Map<String, Entry> entries = values.getOrDefault(category, Map.of());
                List<String> removedIds = removed.getOrDefault(category, List.of());

                if (entries.isEmpty() && removedIds.isEmpty()) {
                    continue;
                }

                JsonObject json = new JsonObject();
                json.addProperty("replace", false);

                JsonObject valuesJson = new JsonObject();
                entries.forEach((id, entry) -> valuesJson.add(id, category.json(entry.value)));
                json.add("values", valuesJson);

                if (!removedIds.isEmpty()) {
                    JsonArray removeJson = new JsonArray();
                    removedIds.forEach(removeJson::add);
                    json.add("remove", removeJson);
                }

                generator.json(ResourceLocation.fromNamespaceAndPath("justdynathings", "data_maps/" + category.path), json);
            }
        }
    }

    public static final class Entry {
        private final Category category;
        private final String id;
        double value;

        Entry(Category category, String id) {
            this.category = category;
            this.id = id;
            this.value = category.defaultValue;
        }

        private Entry set(Category expected, String method, double value) {
            if (expected != category) {
                ConsoleJS.STARTUP.warn("JustDynaThingsEvents.registry('" + category.name + "'): ." + method + "() of '" + id + "' only applies to registry('" + expected.name + "'), ignored");
                return this;
            }

            if (Double.isNaN(value) || value < category.min || value > category.max) {
                double clamped = Double.isNaN(value) ? category.defaultValue : Math.max(category.min, Math.min(category.max, value));
                ConsoleJS.STARTUP.warn("JustDynaThingsEvents.registry('" + category.name + "'): ." + method + "(" + value + ") of '" + id + "' is out of range, using " + clamped);
                value = clamped;
            }

            this.value = value;
            return this;
        }

        public Entry heatEfficiency(float value) {
            return set(Category.THERMO_HEAT_SOURCES, "heatEfficiency", value);
        }

        public Entry coolantEfficiency(float value) {
            return set(Category.THERMO_COOLANTS, "coolantEfficiency", value);
        }

        public Entry durability(int value) {
            return set(Category.FERRICORE_REPAIR, "durability", value);
        }

        public Entry efficiency(float value) {
            return set(Category.BLAZEGOLD_REPAIR, "efficiency", value);
        }

        public Entry percentage(float value) {
            return set(Category.ECLIPSEALLOY_REPAIR, "percentage", value);
        }

        public Entry percentuage(float value) {
            return set(Category.ECLIPSEALLOY_REPAIR, "percentuage", value);
        }
    }

    private final Category category;
    private final Data data;

    public JustDynaThingsRegistryKubeEvent(String category, Data data) {
        Category found = Category.THERMO_HEAT_SOURCES;

        for (Category c : Category.values()) {
            if (c.name.equals(category)) {
                found = c;
            }
        }

        this.category = found;
        this.data = data;
    }

    public Entry create(String id) {
        String key = key(id);
        Entry entry = new Entry(category, key == null ? id : key);

        if (key == null) {
            ConsoleJS.STARTUP.error("JustDynaThingsEvents.registry('" + category.name + "'): invalid id '" + id + "', ignored");
            return entry;
        }

        data.values.computeIfAbsent(category, c -> new LinkedHashMap<>()).put(key, entry);
        List<String> removed = data.removed.get(category);

        if (removed != null) {
            removed.remove(key);
        }

        return entry;
    }

    public JustDynaThingsRegistryKubeEvent remove(String id) {
        String key = key(id);

        if (key == null) {
            ConsoleJS.STARTUP.error("JustDynaThingsEvents.registry('" + category.name + "'): invalid id '" + id + "', ignored");
            return this;
        }

        Map<String, Entry> values = data.values.get(category);

        if (values != null) {
            values.remove(key);
        }

        List<String> removed = data.removed.computeIfAbsent(category, c -> new ArrayList<>());

        if (!removed.contains(key)) {
            removed.add(key);
        }

        return this;
    }

    private static String key(String id) {
        if (id == null) {
            return null;
        }

        String value = id.trim();
        boolean tag = value.startsWith("#");
        ResourceLocation location = ResourceLocation.tryParse(tag ? value.substring(1) : value);
        return location == null ? null : (tag ? "#" + location : location.toString());
    }
}
