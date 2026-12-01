package nadiendev.kjsinfinityextras.compat.ae2;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class EntropyKubeRecipe extends KubeRecipe {
    private String lastOutput = "block";

    static JsonObject state(String id) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        return json;
    }

    private void error(String message) {
        ConsoleJS.SERVER.error("ae2:entropy: " + message, sourceLine, null, null);
    }

    private JsonObject input() {
        JsonObject value = getValue(AE2Schemas.ENTROPY_INPUT);
        return value == null ? new JsonObject() : value.deepCopy();
    }

    private JsonObject output() {
        JsonObject value = getValue(AE2Schemas.ENTROPY_OUTPUT);
        return value == null ? new JsonObject() : value.deepCopy();
    }

    private static JsonObject inputState(JsonObject json) {
        if (json.has("block")) {
            return json.getAsJsonObject("block");
        }

        return json.has("fluid") ? json.getAsJsonObject("fluid") : null;
    }

    private static JsonObject properties(JsonObject state) {
        if (!state.has("properties")) {
            state.add("properties", new JsonObject());
        }

        return state.getAsJsonObject("properties");
    }

    private static JsonElement matcherValue(Object value) {
        if (value instanceof List<?> list) {
            JsonArray array = new JsonArray();

            for (Object o : list) {
                array.add(String.valueOf(o instanceof Double d && d == Math.floor(d) ? (Object) d.longValue() : o));
            }

            return array;
        }

        if (value instanceof Double d && d == Math.floor(d)) {
            return new JsonPrimitive(String.valueOf(d.longValue()));
        }

        return new JsonPrimitive(String.valueOf(value));
    }

    public EntropyKubeRecipe heat() {
        setValue(AE2Schemas.ENTROPY_MODE, "heat");
        return this;
    }

    public EntropyKubeRecipe cool() {
        setValue(AE2Schemas.ENTROPY_MODE, "cool");
        return this;
    }

    public EntropyKubeRecipe inputBlock(String id) {
        JsonObject json = new JsonObject();
        json.add("block", state(id));
        setValue(AE2Schemas.ENTROPY_INPUT, json);
        return this;
    }

    public EntropyKubeRecipe inputFluid(String id) {
        JsonObject json = new JsonObject();
        json.add("fluid", state(id));
        setValue(AE2Schemas.ENTROPY_INPUT, json);
        return this;
    }

    public EntropyKubeRecipe inputProperty(String name, Object value) {
        JsonObject json = input();
        JsonObject state = inputState(json);

        if (state == null) {
            error("set the input block / fluid (constructor, .inputBlock(id) or .inputFluid(id)) before .inputProperty()");
            return this;
        }

        properties(state).add(name, matcherValue(value));
        setValue(AE2Schemas.ENTROPY_INPUT, json);
        return this;
    }

    public EntropyKubeRecipe inputPropertyRange(String name, Object min, Object max) {
        JsonObject json = input();
        JsonObject state = inputState(json);

        if (state == null) {
            error("set the input block / fluid (constructor, .inputBlock(id) or .inputFluid(id)) before .inputPropertyRange()");
            return this;
        }

        JsonObject range = new JsonObject();
        range.add("min", matcherValue(min));
        range.add("max", matcherValue(max));
        properties(state).add(name, range);
        setValue(AE2Schemas.ENTROPY_INPUT, json);
        return this;
    }

    public EntropyKubeRecipe outputBlock(String id) {
        JsonObject json = output();
        json.add("block", state(id));
        lastOutput = "block";
        setValue(AE2Schemas.ENTROPY_OUTPUT, json);
        return this;
    }

    public EntropyKubeRecipe outputFluid(String id) {
        JsonObject json = output();
        json.add("fluid", state(id));
        lastOutput = "fluid";
        setValue(AE2Schemas.ENTROPY_OUTPUT, json);
        return this;
    }

    private JsonObject lastOutputState(JsonObject json, String method) {
        JsonObject state = json.has(lastOutput) ? json.getAsJsonObject(lastOutput) : null;

        if (state == null) {
            error("set .outputBlock(id) or .outputFluid(id) before ." + method + "()");
        }

        return state;
    }

    public EntropyKubeRecipe outputProperty(String name, Object value) {
        JsonObject json = output();
        JsonObject state = lastOutputState(json, "outputProperty");

        if (state != null) {
            properties(state).add(name, matcherValue(value));
            setValue(AE2Schemas.ENTROPY_OUTPUT, json);
        }

        return this;
    }

    public EntropyKubeRecipe keepProperties(boolean keep) {
        JsonObject json = output();
        JsonObject state = lastOutputState(json, "keepProperties");

        if (state == null) {
            return this;
        }

        if (keep) {
            state.addProperty("", true);
        } else {
            state.remove("");
        }

        setValue(AE2Schemas.ENTROPY_OUTPUT, json);
        return this;
    }

    public EntropyKubeRecipe keepProperties() {
        return keepProperties(true);
    }

    public EntropyKubeRecipe drops(ItemStack... stacks) {
        JsonObject json = output();
        JsonArray drops = json.has("drops") ? json.getAsJsonArray("drops") : new JsonArray();

        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                drops.add(ItemStack.CODEC.encodeStart(type.event.registries.json(), stack).getOrThrow());
            }
        }

        json.add("drops", drops);
        setValue(AE2Schemas.ENTROPY_OUTPUT, json);
        return this;
    }

    @Override
    public void serialize() {
        if (newRecipe) {
            String mode = getValue(AE2Schemas.ENTROPY_MODE);

            if (mode == null || !List.of("heat", "cool").contains(mode)) {
                error("mode must be 'heat' or 'cool', got '" + mode + "'");
            }

            JsonObject in = getValue(AE2Schemas.ENTROPY_INPUT);

            if (in == null || in.has("block") == in.has("fluid")) {
                error("the input needs exactly one of .inputBlock(id) / .inputFluid(id)");
            }

            JsonObject out = getValue(AE2Schemas.ENTROPY_OUTPUT);

            if (out == null || out.isEmpty()) {
                error("the output needs .outputBlock(id), .outputFluid(id) and/or .drops(...)");
            }
        }

        super.serialize();
    }
}
