package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public abstract class BossBuilder extends WeightedBuilder {
    private JsonElement name;
    private final List<String> bonusLoot = new ArrayList<>();
    private final Map<String, List<String>> gearSets = new LinkedHashMap<>();
    private JsonElement nbt;
    private JsonObject mount;
    private final JsonArray supportingEntities = new JsonArray();
    private boolean finalizeSpawn;
    private final JsonArray spawnConditions = new JsonArray();

    protected BossBuilder(ResourceLocation id, int defaultWeight) {
        super(id, defaultWeight);
    }

    public BossBuilder name(String name) {
        this.name = new JsonPrimitive(name);
        return this;
    }

    public BossBuilder nameComponent(Context cx, Object component) {
        if (component instanceof Component text) {
            ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, text)
                .ifSuccess(json -> this.name = json)
                .ifError(error -> ConsoleJS.STARTUP.error("Apotheosis '" + id + "': invalid name component: " + error.message()));
            return this;
        }

        this.name = element(cx, component);
        return this;
    }

    public BossBuilder randomName() {
        return name("use_name_generation");
    }

    public BossBuilder bonusLoot(String... lootTables) {
        bonusLoot.addAll(List.of(lootTables));
        return this;
    }

    public BossBuilder gearSets(String tier, String... sets) {
        gearSets.computeIfAbsent(tier(tier), t -> new ArrayList<>()).addAll(List.of(sets));
        return this;
    }

    public BossBuilder allTierGearSets(String... sets) {
        for (String tier : TIERS) {
            gearSets(tier, sets);
        }

        return this;
    }

    public BossBuilder nbt(Context cx, Object nbt) {
        this.nbt = nbtElement(cx, nbt);
        return this;
    }

    public BossBuilder mount(String entity) {
        this.mount = entity(entity, 0, 0, 0);
        return this;
    }

    public BossBuilder mount(Context cx, String entity, Object nbt) {
        this.mount = entity(entity, 0, 0, 0);
        this.mount.add("nbt", nbtElement(cx, nbt));
        return this;
    }

    public BossBuilder supportingEntity(String entity, double x, double y, double z) {
        supportingEntities.add(entity(entity, x, y, z));
        return this;
    }

    public BossBuilder supportingEntity(String entity) {
        return supportingEntity(entity, 0, 0, 0);
    }

    public BossBuilder supportingEntity(Context cx, String entity, Object nbt, double x, double y, double z) {
        JsonObject json = entity(entity, x, y, z);
        json.add("nbt", nbtElement(cx, nbt));
        supportingEntities.add(json);
        return this;
    }

    public BossBuilder finalizeSpawn(boolean value) {
        this.finalizeSpawn = value;
        return this;
    }

    public BossBuilder spawnCondition(Context cx, Object condition) {
        spawnConditions.add(element(cx, condition));
        return this;
    }

    public BossBuilder spawnTypes(String... spawnTypes) {
        spawnConditions.add(spawnTypeCondition(spawnTypes));
        return this;
    }

    public BossBuilder excludedSpawnTypes(String... spawnTypes) {
        JsonObject not = new JsonObject();
        not.addProperty("type", "apotheosis:not");
        not.add("spawn_condition", spawnTypeCondition(spawnTypes));
        spawnConditions.add(not);
        return this;
    }

    private static JsonObject spawnTypeCondition(String... spawnTypes) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "apotheosis:spawn_type");
        JsonArray types = new JsonArray();

        for (String type : spawnTypes) {
            types.add(type.toLowerCase(Locale.ROOT));
        }

        json.add("spawn_types", types);
        return json;
    }

    @HideFromJS
    protected JsonObject basicData() {
        JsonObject json = new JsonObject();
        writeWeights(json);
        writeConstraints(json);

        if (name != null) {
            json.add("name", name.deepCopy());
        }

        if (!bonusLoot.isEmpty()) {
            json.add("bonus_loot", array(bonusLoot));
        }

        if (!gearSets.isEmpty()) {
            JsonObject sets = new JsonObject();
            gearSets.forEach((tier, list) -> sets.add(tier, array(list)));
            json.add("valid_gear_sets", sets);
        }

        if (nbt != null) {
            json.add("nbt", nbt.deepCopy());
        }

        if (mount != null) {
            json.add("mount", mount.deepCopy());
        }

        if (!supportingEntities.isEmpty()) {
            json.add("supporting_entities", supportingEntities.deepCopy());
        }

        if (finalizeSpawn) {
            json.addProperty("finalize", true);
        }

        if (!spawnConditions.isEmpty()) {
            json.add("spawn_conditions", spawnConditions.deepCopy());
        }

        return json;
    }

    private static JsonObject entity(String entity, double x, double y, double z) {
        JsonObject json = new JsonObject();
        json.addProperty("entity", ns(entity, "minecraft"));

        if (x != 0) {
            json.addProperty("x", x);
        }

        if (y != 0) {
            json.addProperty("y", y);
        }

        if (z != 0) {
            json.addProperty("z", z);
        }

        return json;
    }

    static JsonObject buildStats(Consumer<Stats> config) {
        Stats stats = new Stats();
        config.accept(stats);
        return stats.toJson();
    }

    public static class Stats {
        private float enchantChance = 0.25F;
        private int primaryLevel = 20;
        private int secondaryLevel = 12;
        private final JsonArray effects = new JsonArray();
        private final JsonArray attributes = new JsonArray();

        public Stats enchantChance(float chance) {
            this.enchantChance = chance;
            return this;
        }

        public Stats enchantmentLevels(int primary, int secondary) {
            this.primaryLevel = primary;
            this.secondaryLevel = secondary;
            return this;
        }

        public Stats effect(String effect, int amplifier) {
            return effect(effect, amplifier, 1);
        }

        public Stats effect(String effect, int amplifier, float chance) {
            JsonObject json = new JsonObject();
            json.addProperty("effect", ns(effect, "minecraft"));

            if (amplifier != 0) {
                json.addProperty("amplifier", amplifier);
            }

            if (chance < 1) {
                json.addProperty("chance", chance);
            }

            effects.add(json);
            return this;
        }

        public Stats attribute(String attribute, String operation, double value) {
            return attribute(attribute, operation, value, value);
        }

        public Stats attribute(String attribute, String operation, double min, double max) {
            JsonObject json = new JsonObject();
            json.addProperty("attribute", ns(attribute, "minecraft"));
            json.addProperty("operation", operation.toLowerCase(Locale.ROOT));
            json.add("value", step(min, max, 0));
            attributes.add(json);
            return this;
        }

        JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("enchant_chance", enchantChance);
            JsonObject levels = new JsonObject();
            levels.addProperty("primary", primaryLevel);
            levels.addProperty("secondary", secondaryLevel);
            json.add("enchantment_levels", levels);

            if (!effects.isEmpty()) {
                json.add("effects", effects.deepCopy());
            }

            if (!attributes.isEmpty()) {
                json.add("attribute_modifiers", attributes.deepCopy());
            }

            return json;
        }
    }
}
