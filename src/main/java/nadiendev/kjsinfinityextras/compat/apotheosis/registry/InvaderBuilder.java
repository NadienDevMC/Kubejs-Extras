package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

public class InvaderBuilder extends BossBuilder {
    private String entity;
    private float width = 0.6F;
    private float height = 1.95F;
    private final JsonObject stats = new JsonObject();

    public InvaderBuilder(ResourceLocation id) {
        super(id, 50);
    }

    @Override
    public String folder() {
        return "apothic_invaders";
    }

    @Override
    protected String type() {
        return "apotheosis:invader";
    }

    public InvaderBuilder entity(String entity) {
        this.entity = ns(entity, "minecraft");
        return this;
    }

    public InvaderBuilder size(float width, float height) {
        this.width = width;
        this.height = height;
        return this;
    }

    public InvaderBuilder stats(String rarity, Consumer<Stats> config) {
        stats.add(ns(rarity, "apotheosis"), buildStats(config));
        return this;
    }

    @Override
    protected void write(JsonObject json) {
        if (entity == null) {
            throw new IllegalStateException("Invader '" + id + "' has no entity, call entity(...)");
        }

        if (stats.isEmpty()) {
            throw new IllegalStateException("Invader '" + id + "' has no stats, call stats(rarity, s => ...)");
        }

        json.add("basic_data", basicData());
        json.addProperty("entity", entity);
        JsonObject size = new JsonObject();
        size.addProperty("width", width);
        size.addProperty("height", height);
        json.add("size", size);
        json.add("stats", stats.deepCopy());
    }
}
