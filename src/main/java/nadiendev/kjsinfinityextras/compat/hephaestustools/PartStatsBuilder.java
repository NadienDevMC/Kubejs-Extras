package nadiendev.kjsinfinityextras.compat.hephaestustools;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.rhino.util.HideFromJS;

public class PartStatsBuilder {
    private final JsonObject json = new JsonObject();
    private JsonArray traits;

    public PartStatsBuilder durability(int durability) {
        json.addProperty("durability", durability);
        return this;
    }

    public PartStatsBuilder miningSpeed(float speed) {
        json.addProperty("mining_speed", speed);
        return this;
    }

    public PartStatsBuilder attackDamage(float damage) {
        json.addProperty("attack_damage", damage);
        return this;
    }

    public PartStatsBuilder attackSpeed(float speed) {
        json.addProperty("attack_speed", speed);
        return this;
    }

    public PartStatsBuilder tier(Object tier) {
        if (tier instanceof Number number) {
            json.addProperty("tier", number.intValue());
        } else {
            json.addProperty("tier", String.valueOf(tier));
        }

        return this;
    }

    public PartStatsBuilder enchantability(int enchantability) {
        json.addProperty("enchantability", enchantability);
        return this;
    }

    public PartStatsBuilder durabilityMult(float mult) {
        json.addProperty("durability_mult", mult);
        return this;
    }

    public PartStatsBuilder speedMult(float mult) {
        json.addProperty("speed_mult", mult);
        return this;
    }

    public PartStatsBuilder damageMult(float mult) {
        json.addProperty("damage_mult", mult);
        return this;
    }

    public PartStatsBuilder attackSpeedMult(float mult) {
        json.addProperty("attack_speed_mult", mult);
        return this;
    }

    public PartStatsBuilder trait(String trait) {
        json.addProperty("trait", trait);
        return this;
    }

    public PartStatsBuilder trait(String trait, int level) {
        if (traits == null) {
            traits = new JsonArray();
        }

        JsonObject entry = new JsonObject();
        entry.addProperty("id", trait);
        entry.addProperty("level", Math.max(1, level));
        traits.add(entry);
        return this;
    }

    public PartStatsBuilder noTraits() {
        traits = new JsonArray();
        json.remove("trait");
        return this;
    }

    public PartStatsBuilder headShare(float share) {
        json.addProperty("head_share", Math.max(0F, share));
        return this;
    }

    @HideFromJS
    public boolean isEmpty() {
        return json.isEmpty() && traits == null;
    }

    @HideFromJS
    public JsonObject toJson() {
        JsonObject out = json.deepCopy();

        if (traits != null) {
            out.add("traits", traits.deepCopy());
        }

        return out;
    }
}
