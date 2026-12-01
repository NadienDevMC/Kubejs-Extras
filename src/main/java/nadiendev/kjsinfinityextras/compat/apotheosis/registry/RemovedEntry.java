package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

public class RemovedEntry extends ApothDataBuilder {
    private final String folder;

    public RemovedEntry(ResourceLocation id, String folder) {
        super(id);
        this.folder = folder;
    }

    @Override
    public String folder() {
        return folder;
    }

    @Override
    protected String type() {
        return null;
    }

    @Override
    protected void write(JsonObject json) {
        JsonArray conditions = new JsonArray();
        JsonObject condition = new JsonObject();
        condition.addProperty("type", "neoforge:false");
        conditions.add(condition);
        json.add("neoforge:conditions", conditions);
    }
}
