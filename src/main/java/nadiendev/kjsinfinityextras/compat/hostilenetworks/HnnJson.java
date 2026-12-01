package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class HnnJson {
    private static final Pattern COUNT_PREFIX = Pattern.compile("^(\\d+)\\s*x\\s+(.+)$");
    private static final Pattern HEX = Pattern.compile("^[0-9a-fA-F]{6}$");

    private HnnJson() {
    }

    static ResourceLocation id(String name, String defaultNamespace) {
        return name.indexOf(':') >= 0 ? ResourceLocation.parse(name) : ResourceLocation.fromNamespaceAndPath(defaultNamespace, name);
    }

    static JsonElement toJson(Object value) {
        return switch (value) {
            case null -> JsonNull.INSTANCE;
            case JsonElement json -> json;
            case CharSequence text -> new JsonPrimitive(text.toString());
            case Boolean b -> new JsonPrimitive(b);
            case Double d when d == Math.rint(d) && !d.isInfinite() && Math.abs(d) < 1e15 -> new JsonPrimitive(d.longValue());
            case Float f when f == Math.rint(f) && !f.isInfinite() && Math.abs(f) < 1e7 -> new JsonPrimitive(f.longValue());
            case Number n -> new JsonPrimitive(n);
            case Map<?, ?> map -> {
                JsonObject json = new JsonObject();
                map.forEach((k, v) -> json.add(String.valueOf(k), toJson(v)));
                yield json;
            }
            case List<?> list -> {
                JsonArray json = new JsonArray();
                list.forEach(v -> json.add(toJson(v)));
                yield json;
            }
            default -> new JsonPrimitive(String.valueOf(value));
        };
    }

    static JsonObject stack(String value, int count, boolean optional) {
        String id = value.trim();
        Matcher matcher = COUNT_PREFIX.matcher(id);

        if (matcher.matches()) {
            count = Integer.parseInt(matcher.group(1));
            id = matcher.group(2).trim();
        }

        if (count < 1 || count > 99) {
            throw new IllegalArgumentException("Item count must be 1-99, got " + count + " for '" + id + "'");
        }

        JsonObject json = new JsonObject();
        json.addProperty("id", ResourceLocation.parse(id).toString());

        if (optional) {
            json.addProperty("optional", true);
        }

        json.addProperty("count", count);
        return json;
    }

    static JsonObject stack(String value) {
        return stack(value, 1, false);
    }

    static JsonObject ingredient(String value) {
        JsonObject json = new JsonObject();

        if (value.startsWith("#")) {
            json.addProperty("tag", ResourceLocation.parse(value.substring(1)).toString());
        } else {
            json.addProperty("item", ResourceLocation.parse(value).toString());
        }

        return json;
    }

    static String color(Object value) {
        if (value instanceof Number number) {
            return String.format(Locale.ROOT, "#%06X", number.intValue() & 0xFFFFFF);
        }

        String s = String.valueOf(value).trim();

        if (s.startsWith("0x") || s.startsWith("0X")) {
            return "#" + s.substring(2).toUpperCase(Locale.ROOT);
        } else if (HEX.matcher(s).matches()) {
            return "#" + s.toUpperCase(Locale.ROOT);
        }

        return s.startsWith("#") ? s.toUpperCase(Locale.ROOT) : s.toLowerCase(Locale.ROOT);
    }

    static String tierKey(String tier) {
        return tier.startsWith("hostilenetworks:") ? tier.substring("hostilenetworks:".length()) : tier;
    }

    static JsonObject falseCondition() {
        JsonObject json = new JsonObject();
        JsonArray conditions = new JsonArray();
        JsonObject condition = new JsonObject();
        condition.addProperty("type", "neoforge:false");
        conditions.add(condition);
        json.add("neoforge:conditions", conditions);
        return json;
    }
}
