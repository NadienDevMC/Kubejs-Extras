package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonObject;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public abstract class WeightedBuilder extends ApothDataBuilder {
    public static final List<String> TIERS = List.of("haven", "frontier", "ascent", "summit", "pinnacle");

    private int weight;
    private float quality;
    private final Map<String, float[]> tierWeights = new LinkedHashMap<>();

    private final Set<String> tiers = new LinkedHashSet<>();
    private final Set<String> dimensions = new LinkedHashSet<>();
    private final Set<String> biomes = new LinkedHashSet<>();
    private final Set<String> stages = new LinkedHashSet<>();

    protected WeightedBuilder(ResourceLocation id, int defaultWeight) {
        super(id);
        this.weight = defaultWeight;
    }

    public WeightedBuilder weight(int weight) {
        this.weight = weight;
        return this;
    }

    public WeightedBuilder quality(float quality) {
        this.quality = quality;
        return this;
    }

    public WeightedBuilder tierWeight(String tier, int weight, float quality) {
        tierWeights.put(tier(tier), new float[]{weight, quality});
        return this;
    }

    public WeightedBuilder tierWeight(String tier, int weight) {
        return tierWeight(tier, weight, 0);
    }

    public WeightedBuilder tiers(String... tiers) {
        for (String tier : tiers) {
            this.tiers.add(tier(tier));
        }

        return this;
    }

    public WeightedBuilder dimensions(String... dimensions) {
        for (String dimension : dimensions) {
            this.dimensions.add(ns(dimension, "minecraft"));
        }

        return this;
    }

    public WeightedBuilder biomes(String... biomes) {
        for (String biome : biomes) {
            this.biomes.add(biome.startsWith("#") ? biome : ns(biome, "minecraft"));
        }

        return this;
    }

    public WeightedBuilder stages(String... stages) {
        this.stages.addAll(List.of(stages));
        return this;
    }

    @HideFromJS
    protected JsonObject weightsJson() {
        if (tierWeights.isEmpty()) {
            return weightJson(weight, quality);
        }

        JsonObject json = new JsonObject();

        for (String tier : TIERS) {
            float[] w = tierWeights.get(tier);
            json.add(tier, w == null ? weightJson(0, 0) : weightJson((int) w[0], w[1]));
        }

        return json;
    }

    @HideFromJS
    protected void writeWeights(JsonObject json) {
        json.add("weights", weightsJson());
    }

    @HideFromJS
    protected void writeConstraints(JsonObject json) {
        if (tiers.isEmpty() && dimensions.isEmpty() && biomes.isEmpty() && stages.isEmpty()) {
            return;
        }

        JsonObject constraints = new JsonObject();

        if (!tiers.isEmpty()) {
            constraints.add("tiers", array(tiers));
        }

        if (!dimensions.isEmpty()) {
            constraints.add("dimensions", array(dimensions));
        }

        if (!biomes.isEmpty()) {
            constraints.add("biomes", holderSet(biomes));
        }

        if (!stages.isEmpty()) {
            constraints.add("stages", array(stages));
        }

        json.add("constraints", constraints);
    }

    static JsonObject weightJson(int weight, float quality) {
        JsonObject json = new JsonObject();
        json.addProperty("weight", weight);

        if (quality != 0) {
            json.addProperty("quality", quality);
        }

        return json;
    }

    static String tier(String tier) {
        String t = tier.toLowerCase(Locale.ROOT);

        if (!TIERS.contains(t)) {
            throw new IllegalArgumentException("Unknown world tier '" + tier + "', expected one of " + TIERS);
        }

        return t;
    }
}
