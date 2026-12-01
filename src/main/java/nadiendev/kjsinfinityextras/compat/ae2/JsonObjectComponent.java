package nadiendev.kjsinfinityextras.compat.ae2;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.util.ExtraCodecs;

import java.util.function.Function;

public record JsonObjectComponent(RecipeComponentType<?> type) implements RecipeComponent<JsonObject> {
    public static final RecipeComponentType<JsonObject> TYPE = RecipeComponentType.unit(KubeJSInfinityExtras.id("ae2_json_object"), JsonObjectComponent::new);

    private static final Codec<JsonObject> CODEC = ExtraCodecs.JSON.comapFlatMap(
        json -> json.isJsonObject() ? DataResult.success(json.getAsJsonObject()) : DataResult.error(() -> "Expected a JSON object, got " + json),
        Function.identity()
    );

    @Override
    public Codec<JsonObject> codec() {
        return CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.STRING;
    }

    @Override
    public JsonObject wrap(RecipeScriptContext cx, Object from) {
        if (from instanceof JsonObject json) {
            return json;
        }

        if (from instanceof JsonElement json && json.isJsonPrimitive()) {
            from = json.getAsString();
        }

        if (from instanceof CharSequence text) {
            JsonObject wrapper = new JsonObject();
            wrapper.add("block", EntropyKubeRecipe.state(text.toString()));
            return wrapper;
        }

        throw new IllegalArgumentException("Expected a block id, got " + from);
    }

    @Override
    public boolean allowEmpty() {
        return true;
    }

    @Override
    public boolean isEmpty(JsonObject value) {
        return value == null || value.isEmpty();
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
