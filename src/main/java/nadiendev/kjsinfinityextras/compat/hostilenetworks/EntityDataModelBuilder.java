package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class EntityDataModelBuilder extends DataModelBuilder {
    private String entity;
    private final List<String> variants = new ArrayList<>();

    public EntityDataModelBuilder(ResourceLocation id) {
        super(id);
    }

    public EntityDataModelBuilder entity(String entity) {
        this.entity = ResourceLocation.parse(entity).toString();
        return this;
    }

    public EntityDataModelBuilder variant(String entity) {
        variants.add(ResourceLocation.parse(entity).toString());
        return this;
    }

    public EntityDataModelBuilder variants(String... entities) {
        for (String entity : entities) {
            variant(entity);
        }

        return this;
    }

    @Override
    protected void writeTarget(JsonObject json) {
        if (entity == null) {
            throw new IllegalStateException("Data model '" + id + "' has no .entity(id)");
        }

        json.addProperty("type", "hostilenetworks:entity_data_model");
        json.addProperty("entity", entity);
        JsonArray array = new JsonArray();
        variants.forEach(array::add);
        json.add("variants", array);
    }
}
