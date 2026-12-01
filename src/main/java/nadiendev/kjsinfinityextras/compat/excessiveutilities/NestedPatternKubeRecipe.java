package nadiendev.kjsinfinityextras.compat.excessiveutilities;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;

public class NestedPatternKubeRecipe extends KubeRecipe {
    @Override
    public void deserialize(boolean merge) {
        JsonObject original = json;

        if (original != null && original.get("pattern") instanceof JsonObject nested) {
            JsonObject flat = original.deepCopy();
            flat.remove("pattern");

            if (nested.get("pattern") != null) {
                flat.add("pattern", nested.get("pattern").deepCopy());
            }

            if (nested.get("key") != null) {
                flat.add("key", nested.get("key").deepCopy());
            }

            json = flat;

            try {
                super.deserialize(merge);
            } finally {
                json = original;
            }
        } else {
            super.deserialize(merge);
        }
    }

    @Override
    public void serialize() {
        super.serialize();

        JsonElement pattern = json.get("pattern");

        if (pattern != null && pattern.isJsonArray()) {
            JsonObject nested = new JsonObject();
            nested.add("key", json.has("key") ? json.remove("key") : new JsonObject());
            nested.add("pattern", json.remove("pattern"));
            json.add("pattern", nested);
        } else if (pattern instanceof JsonObject nested && json.has("key")) {
            nested.add("key", json.remove("key"));
        }
    }
}
