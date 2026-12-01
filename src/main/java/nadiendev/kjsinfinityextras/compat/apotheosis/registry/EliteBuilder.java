package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

public class EliteBuilder extends BossBuilder {
    private final Set<String> entities = new LinkedHashSet<>();
    private float successChance = 0.05F;
    private JsonObject stats;
    private float affixChance = -1;
    private final Set<String> affixRarities = new LinkedHashSet<>();

    public EliteBuilder(ResourceLocation id) {
        super(id, 50);
    }

    @Override
    public String folder() {
        return "apothic_elites";
    }

    @Override
    protected String type() {
        return "apotheosis:elite";
    }

    public EliteBuilder entities(String... entities) {
        for (String entity : entities) {
            this.entities.add(ns(entity, "minecraft"));
        }

        return this;
    }

    public EliteBuilder successChance(float chance) {
        this.successChance = chance;
        return this;
    }

    public EliteBuilder stats(Consumer<Stats> config) {
        this.stats = buildStats(config);
        return this;
    }

    public EliteBuilder affixItem(float chance, String... rarities) {
        this.affixChance = chance;

        for (String rarity : rarities) {
            this.affixRarities.add(ns(rarity, "apotheosis"));
        }

        return this;
    }

    @Override
    protected void write(JsonObject json) {
        if (entities.isEmpty()) {
            throw new IllegalStateException("Elite '" + id + "' has no entities, call entities(...)");
        }

        json.add("basic_data", basicData());
        json.addProperty("success_chance", successChance);
        json.add("entities", holderSet(entities));
        json.add("stats", stats == null ? buildStats(s -> {}) : stats.deepCopy());

        if (affixChance >= 0) {
            JsonObject affix = new JsonObject();
            affix.addProperty("affix_chance", affixChance);

            if (!affixRarities.isEmpty()) {
                affix.add("rarities", array(affixRarities));
            }

            json.add("affix_data", affix);
        }
    }
}
