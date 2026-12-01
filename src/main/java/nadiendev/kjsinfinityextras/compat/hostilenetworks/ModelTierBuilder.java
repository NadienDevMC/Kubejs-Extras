package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import com.google.gson.JsonObject;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class ModelTierBuilder {
    public final transient ResourceLocation id;

    private int requiredData;
    private int dataGained = 1;
    private String color = "white";
    private float accuracy = 0.5F;
    private boolean canSim = true;
    private String displayName;
    private String lang;

    public ModelTierBuilder(ResourceLocation id) {
        this.id = id;
    }

    public ModelTierBuilder requiredData(int amount) {
        this.requiredData = Math.max(0, amount);
        return this;
    }

    public ModelTierBuilder dataGained(int amount) {
        this.dataGained = Math.max(0, amount);
        return this;
    }

    public ModelTierBuilder color(Object color) {
        this.color = HnnJson.color(color);
        return this;
    }

    public ModelTierBuilder accuracy(float accuracy) {
        if (accuracy < 0F || accuracy > 64F) {
            throw new IllegalArgumentException("Model tier '" + id + "': accuracy must be 0-64");
        }

        this.accuracy = accuracy;
        return this;
    }

    public ModelTierBuilder canSim(boolean canSim) {
        this.canSim = canSim;
        return this;
    }

    public ModelTierBuilder displayName(String name) {
        this.displayName = name;
        return this;
    }

    public ModelTierBuilder lang(String key) {
        this.lang = key;
        return this;
    }

    @HideFromJS
    public String langKey() {
        return "hostilenetworks.tier." + id.getPath();
    }

    @HideFromJS
    @Nullable
    public String displayName() {
        return displayName;
    }

    @HideFromJS
    @Nullable
    public String customLang() {
        return lang;
    }

    @HideFromJS
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("required_data", requiredData);
        json.addProperty("data_gained", dataGained);
        json.addProperty("color", color);
        json.addProperty("accuracy", accuracy);
        json.addProperty("can_sim", canSim);
        return json;
    }
}
