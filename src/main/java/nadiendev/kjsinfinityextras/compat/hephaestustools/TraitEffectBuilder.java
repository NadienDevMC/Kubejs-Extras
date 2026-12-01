package nadiendev.kjsinfinityextras.compat.hephaestustools;

import com.google.gson.JsonObject;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.hephaestus.HephaestusJson;

import java.util.Locale;
import java.util.Map;

public class TraitEffectBuilder {
    static final String NS = "hephaestus_tools";

    private final JsonObject json;

    TraitEffectBuilder(String type) {
        json = new JsonObject();
        json.addProperty("type", HephaestusJson.typeId(type, NS));
    }

    public TraitEffectBuilder amount(Object amount) {
        json.add("amount", HephaestusJson.levelValue(amount));
        return this;
    }

    public TraitEffectBuilder multiply() {
        json.addProperty("operation", "multiply");
        return this;
    }

    public TraitEffectBuilder add() {
        json.addProperty("operation", "add");
        return this;
    }

    public TraitEffectBuilder operation(String operation) {
        String value = operation.toLowerCase(Locale.ROOT);

        if (value.equals("add") || value.equals("multiply")) {
            json.addProperty("operation", value);
        } else {
            HephaestusJson.error("Trait effect: unknown operation '" + operation + "', expected 'add' or 'multiply'");
        }

        return this;
    }

    public TraitEffectBuilder scale(String type) {
        JsonObject scale = new JsonObject();
        scale.addProperty("type", HephaestusJson.typeId(type, NS));
        json.add("scale", scale);
        return this;
    }

    public TraitEffectBuilder scale(String type, Number below) {
        JsonObject scale = new JsonObject();
        String id = HephaestusJson.typeId(type, NS);
        scale.addProperty("type", id);

        if (id.endsWith(":depth")) {
            scale.addProperty("below", below.intValue());
        } else {
            scale.addProperty("below", below.floatValue());
        }

        json.add("scale", scale);
        return this;
    }

    public TraitEffectBuilder max(Object max) {
        json.add("max", HephaestusJson.levelValue(max));
        return this;
    }

    public TraitEffectBuilder condition(String type) {
        JsonObject condition = new JsonObject();
        condition.addProperty("type", HephaestusJson.typeId(type, NS));
        json.add("condition", condition);
        return this;
    }

    public TraitEffectBuilder condition(String type, String value) {
        JsonObject condition = new JsonObject();
        String id = HephaestusJson.typeId(type, NS);
        condition.addProperty("type", id);

        if (id.endsWith(":equipped")) {
            condition.addProperty("slot", value);
        } else if (id.endsWith(":target_in_tag")) {
            condition.addProperty("tag", value.startsWith("#") ? value.substring(1) : value);
        } else {
            HephaestusJson.warn("Trait effect: condition '" + id + "' has no known option, use .conditionField(key, value)");
        }

        json.add("condition", condition);
        return this;
    }

    public TraitEffectBuilder conditionJson(Map<String, Object> condition) {
        json.add("condition", HephaestusJson.toJson(condition));
        return this;
    }

    public TraitEffectBuilder conditionField(String key, Object value) {
        if (!(json.get("condition") instanceof JsonObject condition)) {
            HephaestusJson.error("Trait effect: conditionField('" + key + "', ...) needs .condition(type) before it");
            return this;
        }

        condition.add(key, HephaestusJson.toJson(value));
        return this;
    }

    public TraitEffectBuilder noCondition() {
        json.remove("condition");
        return this;
    }

    public TraitEffectBuilder set(String key, Object value) {
        json.add(key, HephaestusJson.toJson(value));
        return this;
    }

    @HideFromJS
    JsonObject json() {
        return json;
    }
}
