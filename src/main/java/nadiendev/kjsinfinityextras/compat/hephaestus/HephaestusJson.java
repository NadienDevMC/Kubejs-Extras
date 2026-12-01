package nadiendev.kjsinfinityextras.compat.hephaestus;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Array;
import java.util.Locale;
import java.util.Map;

public final class HephaestusJson {
    private HephaestusJson() {
    }

    public static ResourceLocation id(String name, String defaultNamespace) {
        String value = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        ResourceLocation id = value.indexOf(':') >= 0 ? ResourceLocation.tryParse(value) : ResourceLocation.tryBuild(defaultNamespace, value);

        if (id == null || value.isEmpty()) {
            error("Invalid id '" + name + "', using '" + defaultNamespace + ":invalid'");
            return ResourceLocation.fromNamespaceAndPath(defaultNamespace, "invalid");
        }

        return id;
    }

    public static JsonObject ingredient(String value) {
        JsonObject json = new JsonObject();
        String trimmed = value.trim();

        if (trimmed.startsWith("#")) {
            json.addProperty("tag", trimmed.substring(1));
        } else {
            json.addProperty("item", trimmed);
        }

        return json;
    }

    public static JsonObject fluid(String id, int amount) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        json.addProperty("amount", amount);
        return json;
    }

    public static int color(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }

        String s = String.valueOf(value).trim();

        if (s.startsWith("#")) {
            s = s.substring(1);
        } else if (s.startsWith("0x") || s.startsWith("0X")) {
            s = s.substring(2);
        }

        try {
            return (int) Long.parseLong(s, 16);
        } catch (NumberFormatException ex) {
            error("Invalid colour '" + value + "', using white");
            return 0xFFFFFF;
        }
    }

    public static JsonElement toJson(@Nullable Object value) {
        if (value == null) {
            return JsonNull.INSTANCE;
        } else if (value instanceof JsonElement element) {
            return element;
        } else if (value instanceof Boolean bool) {
            return new JsonPrimitive(bool);
        } else if (value instanceof Number number) {
            double d = number.doubleValue();
            return d == Math.rint(d) && !Double.isInfinite(d) && Math.abs(d) < Integer.MAX_VALUE ? new JsonPrimitive((int) d) : new JsonPrimitive(d);
        } else if (value instanceof CharSequence || value instanceof Character) {
            return new JsonPrimitive(value.toString());
        } else if (value instanceof Map<?, ?> map) {
            JsonObject json = new JsonObject();
            map.forEach((k, v) -> json.add(String.valueOf(k), toJson(v)));
            return json;
        } else if (value instanceof Iterable<?> iterable) {
            JsonArray array = new JsonArray();
            iterable.forEach(v -> array.add(toJson(v)));
            return array;
        } else if (value.getClass().isArray()) {
            JsonArray array = new JsonArray();
            int length = Array.getLength(value);

            for (int i = 0; i < length; i++) {
                array.add(toJson(Array.get(value, i)));
            }

            return array;
        }

        return new JsonPrimitive(value.toString());
    }

    public static JsonElement levelValue(Object value) {
        if (value instanceof Number number) {
            return new JsonPrimitive(number.floatValue());
        }

        if (value instanceof Iterable<?> || (value != null && value.getClass().isArray())) {
            JsonElement json = toJson(value);
            JsonArray out = new JsonArray();

            for (JsonElement element : json.getAsJsonArray()) {
                out.add(element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber() ? new JsonPrimitive(element.getAsFloat()) : element);
            }

            if (out.isEmpty()) {
                error("Empty per-level value list, using 0");
                return new JsonPrimitive(0F);
            }

            return out;
        }

        try {
            return new JsonPrimitive(Float.parseFloat(String.valueOf(value)));
        } catch (NumberFormatException ex) {
            error("Invalid number '" + value + "', using 0");
            return new JsonPrimitive(0F);
        }
    }

    public static String typeId(String type, String namespace) {
        return type.indexOf(':') >= 0 ? type : namespace + ":" + type;
    }

    public static void warn(String message) {
        ConsoleJS.STARTUP.warn("[KubeJS Infinity Extras] " + message);
        KubeJSInfinityExtras.LOGGER.warn(message);
    }

    public static void error(String message) {
        ConsoleJS.STARTUP.error("[KubeJS Infinity Extras] " + message);
        KubeJSInfinityExtras.LOGGER.error(message);
    }

    public static void error(String message, Throwable ex) {
        ConsoleJS.STARTUP.error("[KubeJS Infinity Extras] " + message + ": " + ex);
        KubeJSInfinityExtras.LOGGER.error(message, ex);
    }
}
