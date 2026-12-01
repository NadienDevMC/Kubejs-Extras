package nadiendev.kjsinfinityextras.compat.hephaestustools;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

public class ToolTraitsBuilder {
    static final Map<ResourceLocation, ToolTraitsBuilder> ALL = new LinkedHashMap<>();

    public final ResourceLocation tool;
    private final JsonArray traits = new JsonArray();
    private boolean replace;

    public ToolTraitsBuilder(ResourceLocation tool) {
        this.tool = tool;
    }

    public ToolTraitsBuilder trait(String trait) {
        return trait(trait, 1);
    }

    public ToolTraitsBuilder trait(String trait, int level) {
        JsonObject entry = new JsonObject();
        entry.addProperty("id", trait);
        entry.addProperty("level", Math.max(1, level));
        traits.add(entry);
        return this;
    }

    public ToolTraitsBuilder replace() {
        this.replace = true;
        return this;
    }

    @HideFromJS
    public void generate(KubeDataGenerator generator) {
        JsonObject json = new JsonObject();
        json.addProperty("tool", tool.toString());
        json.add("traits", traits.deepCopy());
        ResourceLocation file = replace
            ? tool.withPath("hephaestus_tools/tool_traits/" + tool.getPath())
            : ResourceLocation.fromNamespaceAndPath("kubejs", "hephaestus_tools/tool_traits/" + tool.getNamespace() + "/" + tool.getPath());
        generator.json(file, json);
    }
}
