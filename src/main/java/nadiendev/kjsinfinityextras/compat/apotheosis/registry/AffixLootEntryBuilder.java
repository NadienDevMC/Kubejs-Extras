package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashSet;
import java.util.Set;

public class AffixLootEntryBuilder extends WeightedBuilder {
    private JsonObject stack;
    private final Set<String> rarities = new LinkedHashSet<>();

    public AffixLootEntryBuilder(ResourceLocation id) {
        super(id, 10);
    }

    @Override
    public String folder() {
        return "affix_loot_entries";
    }

    @Override
    protected String type() {
        return "apotheosis:affix_loot_entry";
    }

    public AffixLootEntryBuilder item(String item) {
        this.stack = ItemJson.stack(item);
        return this;
    }

    public AffixLootEntryBuilder rarities(String... rarities) {
        for (String rarity : rarities) {
            this.rarities.add(ns(rarity, "apotheosis"));
        }

        return this;
    }

    @Override
    protected void write(JsonObject json) {
        if (stack == null) {
            throw new IllegalStateException("Affix loot entry '" + id + "' has no item, call item(...)");
        }

        writeWeights(json);
        writeConstraints(json);
        json.add("stack", stack.deepCopy());

        if (!rarities.isEmpty()) {
            json.add("rarities", array(rarities));
        }
    }
}
