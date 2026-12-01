package nadiendev.kjsinfinityextras.compat.enchanted;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RiteBuilder {
    static final List<RiteBuilder> ALL = new ArrayList<>();
    private static final Pattern COUNTED = Pattern.compile("^(\\d+)\\s*x\\s+(.+)$");

    public final ResourceLocation id;
    private final JsonArray items = new JsonArray();
    private final Map<String, String> shapes = new LinkedHashMap<>();
    private final JsonArray entities = new JsonArray();
    private final JsonArray dimensions = new JsonArray();
    private int power;
    private int tickPower;
    private String weather;
    private int timeFrom = -1;
    private int timeTo = -1;
    private JsonObject factory;
    private String name;
    private String langKey;

    public RiteBuilder(ResourceLocation id) {
        this.id = id;
    }

    public RiteBuilder items(Context cx, Object items) {
        JsonElement json = JsonUtils.of(cx, items);

        if (json instanceof JsonArray array) {
            array.forEach(e -> this.items.add(itemStack(e)));
        } else {
            this.items.add(itemStack(json));
        }

        return this;
    }

    public RiteBuilder shape(String shape, String chalk) {
        shapes.put(shape, chalk);
        return this;
    }

    public RiteBuilder smallCircle(String chalk) {
        return shape("enchanted:small_circle", chalk);
    }

    public RiteBuilder mediumCircle(String chalk) {
        return shape("enchanted:medium_circle", chalk);
    }

    public RiteBuilder largeCircle(String chalk) {
        return shape("enchanted:large_circle", chalk);
    }

    public RiteBuilder entities(String... entityTypes) {
        for (String entity : entityTypes) {
            entities.add(entity);
        }

        return this;
    }

    public RiteBuilder power(int power) {
        this.power = power;
        return this;
    }

    public RiteBuilder tickPower(int tickPower) {
        this.tickPower = tickPower;
        return this;
    }

    public RiteBuilder weather(String weather) {
        this.weather = weather;
        return this;
    }

    public RiteBuilder time(int from, int to) {
        this.timeFrom = from;
        this.timeTo = to;
        return this;
    }

    public RiteBuilder dimensions(String... dimensions) {
        for (String dimension : dimensions) {
            this.dimensions.add(dimension);
        }

        return this;
    }

    public RiteBuilder factory(Context cx, String type, Object options) {
        JsonElement json = options == null ? new JsonObject() : JsonUtils.of(cx, options);
        JsonObject object = json instanceof JsonObject o ? o.deepCopy() : new JsonObject();
        object.addProperty("type", type.indexOf(':') >= 0 ? type : "enchanted:" + type);
        this.factory = object;
        return this;
    }

    public RiteBuilder factory(Context cx, String type) {
        return factory(cx, type, null);
    }

    public RiteBuilder createItem(Context cx, Object items) {
        JsonElement json = JsonUtils.of(cx, items);
        JsonArray array = new JsonArray();

        if (json instanceof JsonArray list) {
            list.forEach(e -> array.add(itemStack(e)));
        } else {
            array.add(itemStack(json));
        }

        JsonObject object = new JsonObject();
        object.addProperty("type", "enchanted:create_item");
        object.add("items", array);
        this.factory = object;
        return this;
    }

    public RiteBuilder factoryOption(Context cx, String key, Object value) {
        if (factory == null) {
            ConsoleJS.STARTUP.error("Rite '" + id + "': factoryOption('" + key + "', ...) needs .factory(type) before it");
            return this;
        }

        try {
            factory.add(key, JsonUtils.of(cx, value));
        } catch (Exception ex) {
            ConsoleJS.STARTUP.error("Rite '" + id + "': invalid value for factory option '" + key + "': " + ex.getMessage());
        }

        return this;
    }

    public RiteBuilder command(Context cx, Object options) {
        if (options instanceof CharSequence text) {
            return commandStep(text.toString());
        }

        return factory(cx, "enchanted:command", options);
    }

    public RiteBuilder commandStep(String... commands) {
        JsonObject object = commandFactory();
        JsonArray step = new JsonArray();

        for (String command : commands) {
            step.add(command);
        }

        object.getAsJsonArray("commands").add(step);
        return this;
    }

    public RiteBuilder commandDelay(int ticks) {
        commandFactory().addProperty("delay", ticks);
        return this;
    }

    private JsonObject commandFactory() {
        if (factory == null || !"enchanted:command".equals(factory.has("type") ? factory.get("type").getAsString() : null)) {
            factory = new JsonObject();
            factory.addProperty("type", "enchanted:command");
        }

        if (!(factory.get("commands") instanceof JsonArray)) {
            factory.add("commands", new JsonArray());
        }

        return factory;
    }

    public RiteBuilder name(String name) {
        this.name = name;
        return this;
    }

    public RiteBuilder lang(String key) {
        this.langKey = key;
        return this;
    }

    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        ScriptLang.generateFixed(event, id.getNamespace(), "rite." + id.getNamespace() + "." + id.getPath(), langKey, name, id.getPath());
    }

    @HideFromJS
    public JsonObject toJson() {
        if (factory == null) {
            throw new IllegalStateException("Rite '" + id + "' has no factory, call createItem(...) or factory(...)");
        }

        JsonObject json = new JsonObject();
        json.add("items", items.deepCopy());

        if (!shapes.isEmpty()) {
            JsonObject shapeJson = new JsonObject();
            shapes.forEach(shapeJson::addProperty);
            json.add("shapes", shapeJson);
        }

        if (!entities.isEmpty()) {
            json.add("entities", entities.deepCopy());
        }

        if (power > 0) {
            json.addProperty("power", power);
        }

        if (tickPower > 0) {
            json.addProperty("tick_power", tickPower);
        }

        if (weather != null) {
            json.addProperty("weather", weather);
        }

        if (timeFrom >= 0 && timeTo >= 0) {
            JsonArray time = new JsonArray();
            time.add(timeFrom);
            time.add(timeTo);
            json.add("time", time);
        }

        if (!dimensions.isEmpty()) {
            json.add("dimensions", dimensions.deepCopy());
        }

        json.add("factory", factory.deepCopy());
        return json;
    }

    @HideFromJS
    public ResourceLocation dataPath() {
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "enchanted/circle_magic/rite/" + id.getPath());
    }

    static JsonObject itemStack(JsonElement element) {
        if (element instanceof JsonObject object) {
            JsonObject copy = object.deepCopy();

            if (!copy.has("id") && copy.has("item")) {
                copy.add("id", copy.remove("item"));
            }

            if (!copy.has("count")) {
                copy.addProperty("count", 1);
            }

            return copy;
        }

        if (element instanceof JsonPrimitive primitive && primitive.isString()) {
            String value = primitive.getAsString().trim();
            JsonObject json = new JsonObject();
            Matcher matcher = COUNTED.matcher(value);

            if (matcher.matches()) {
                json.addProperty("id", matcher.group(2).trim());
                json.addProperty("count", Integer.parseInt(matcher.group(1)));
            } else {
                json.addProperty("id", value);
                json.addProperty("count", 1);
            }

            return json;
        }

        throw new IllegalArgumentException("Invalid item stack: " + element);
    }
}
