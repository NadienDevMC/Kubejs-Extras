package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GearSetBuilder extends ApothDataBuilder {
    private static final List<String> SLOTS = List.of("mainhands", "offhands", "helmets", "chestplates", "leggings", "boots");

    private int weight = 10;
    private float quality;
    private final Set<String> tags = new LinkedHashSet<>();
    private final Map<String, JsonArray> slots = new LinkedHashMap<>();

    public GearSetBuilder(ResourceLocation id) {
        super(id);
    }

    @Override
    public String folder() {
        return "gear_sets";
    }

    @Override
    protected String type() {
        return "placebo:gear_set";
    }

    public GearSetBuilder weight(int weight) {
        this.weight = weight;
        return this;
    }

    public GearSetBuilder quality(float quality) {
        this.quality = quality;
        return this;
    }

    public GearSetBuilder tags(String... tags) {
        for (String tag : tags) {
            this.tags.add(tag.startsWith("#") ? tag.substring(1) : tag);
        }

        return this;
    }

    public GearSetBuilder mainhand(String item, int weight) {
        return add("mainhands", item, weight, -1);
    }

    public GearSetBuilder mainhand(String item, int weight, float dropChance) {
        return add("mainhands", item, weight, dropChance);
    }

    public GearSetBuilder offhand(String item, int weight) {
        return add("offhands", item, weight, -1);
    }

    public GearSetBuilder offhand(String item, int weight, float dropChance) {
        return add("offhands", item, weight, dropChance);
    }

    public GearSetBuilder helmet(String item, int weight) {
        return add("helmets", item, weight, -1);
    }

    public GearSetBuilder helmet(String item, int weight, float dropChance) {
        return add("helmets", item, weight, dropChance);
    }

    public GearSetBuilder chestplate(String item, int weight) {
        return add("chestplates", item, weight, -1);
    }

    public GearSetBuilder chestplate(String item, int weight, float dropChance) {
        return add("chestplates", item, weight, dropChance);
    }

    public GearSetBuilder leggings(String item, int weight) {
        return add("leggings", item, weight, -1);
    }

    public GearSetBuilder leggings(String item, int weight, float dropChance) {
        return add("leggings", item, weight, dropChance);
    }

    public GearSetBuilder boots(String item, int weight) {
        return add("boots", item, weight, -1);
    }

    public GearSetBuilder boots(String item, int weight, float dropChance) {
        return add("boots", item, weight, dropChance);
    }

    private GearSetBuilder add(String slot, String item, int weight, float dropChance) {
        JsonObject json = new JsonObject();
        json.add("stack", ItemJson.stack(item));
        json.addProperty("weight", weight);

        if (dropChance >= 0) {
            json.addProperty("drop_chance", dropChance);
        }

        slots.computeIfAbsent(slot, s -> new JsonArray()).add(json);
        return this;
    }

    @Override
    protected void write(JsonObject json) {
        json.addProperty("weight", weight);

        if (quality != 0) {
            json.addProperty("quality", quality);
        }

        for (String slot : SLOTS) {
            JsonArray items = slots.get(slot);

            if (items != null) {
                json.add(slot, items.deepCopy());
            }
        }

        json.add("tags", array(tags));
    }
}
