package nadiendev.kjsinfinityextras.compat.ae2;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;

public class TransformKubeRecipe extends KubeRecipe {
    public TransformKubeRecipe explosion() {
        JsonObject json = new JsonObject();
        json.addProperty("type", "explosion");
        setValue(AE2Schemas.TRANSFORM_CIRCUMSTANCE, json);
        return this;
    }

    public TransformKubeRecipe fluid(String fluidTag) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "fluid");
        json.addProperty("tag", fluidTag.startsWith("#") ? fluidTag.substring(1) : fluidTag);
        setValue(AE2Schemas.TRANSFORM_CIRCUMSTANCE, json);
        return this;
    }

    public TransformKubeRecipe water() {
        return fluid("minecraft:water");
    }
}
