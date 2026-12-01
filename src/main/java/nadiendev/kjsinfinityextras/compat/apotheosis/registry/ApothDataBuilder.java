package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import com.mojang.serialization.JsonOps;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public abstract class ApothDataBuilder {
    public final ResourceLocation id;
    private final JsonObject extra = new JsonObject();

    protected ApothDataBuilder(ResourceLocation id) {
        this.id = id;
    }

    public ApothDataBuilder json(Context cx, Object json) {
        if (JsonUtils.of(cx, json) instanceof JsonObject object) {
            object.entrySet().forEach(e -> extra.add(e.getKey(), e.getValue().deepCopy()));
        } else {
            throw new IllegalArgumentException("json(...) expects an object, got " + json);
        }

        return this;
    }

    public ApothDataBuilder field(Context cx, String key, Object value) {
        try {
            extra.add(key, element(cx, value));
        } catch (Exception ex) {
            ConsoleJS.STARTUP.error("Apotheosis '" + id + "': invalid value for field '" + key + "': " + ex.getMessage());
        }

        return this;
    }

    static JsonElement nbtElement(Context cx, Object value) {
        if (value instanceof CharSequence text) {
            try {
                return NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE, TagParser.parseTag(text.toString()));
            } catch (Exception ex) {
                ConsoleJS.STARTUP.error("Apotheosis: invalid SNBT '" + text + "': " + ex.getMessage());
                return null;
            }
        }

        return element(cx, value);
    }

    @HideFromJS
    public abstract String folder();

    @HideFromJS
    protected abstract String type();

    @HideFromJS
    protected abstract void write(JsonObject json);

    @HideFromJS
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        String type = type();

        if (type != null) {
            json.addProperty("type", type);
        }

        write(json);
        extra.entrySet().forEach(e -> json.add(e.getKey(), e.getValue().deepCopy()));
        return json;
    }

    @HideFromJS
    public ResourceLocation dataPath() {
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), folder() + "/" + id.getPath());
    }

    @HideFromJS
    public void generateLang(LangKubeEvent event) {
    }

    @HideFromJS
    public void generateAssets(KubeAssetGenerator generator) {
    }

    static String ns(String id, String defaultNamespace) {
        return id.indexOf(':') >= 0 || id.startsWith("#") ? id : defaultNamespace + ":" + id;
    }

    static JsonArray array(Collection<String> values) {
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        return array;
    }

    static JsonElement holderSet(Collection<String> values) {
        if (values.size() == 1) {
            return new JsonPrimitive(values.iterator().next());
        }

        return array(values);
    }

    static JsonElement step(double min, double max, double step) {
        if (min == max) {
            return new JsonPrimitive(min);
        }

        JsonObject json = new JsonObject();
        json.addProperty("min", min);
        json.addProperty("max", max);

        if (step > 0) {
            json.addProperty("step", step);
        }

        return json;
    }

    static JsonElement element(Context cx, Object value) {
        return JsonUtils.of(cx, value);
    }

    static <K, V> Map<K, V> map() {
        return new LinkedHashMap<>();
    }
}
