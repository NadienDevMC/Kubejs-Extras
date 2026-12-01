package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ItemJson {
    private static final Pattern COUNTED = Pattern.compile("^(\\d+)\\s*x\\s+(.+)$");

    private ItemJson() {
    }

    static JsonObject stack(String value) {
        String s = value.trim();
        int count = 1;
        Matcher matcher = COUNTED.matcher(s);

        if (matcher.matches()) {
            count = Integer.parseInt(matcher.group(1));
            s = matcher.group(2).trim();
        }

        JsonObject json = new JsonObject();
        json.addProperty("id", s.indexOf(':') >= 0 ? s : "minecraft:" + s);
        json.addProperty("count", count);
        return json;
    }
}
