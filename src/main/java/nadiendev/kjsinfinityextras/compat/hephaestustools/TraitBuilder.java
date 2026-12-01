package nadiendev.kjsinfinityextras.compat.hephaestustools;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.hephaestus.HephaestusJson;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public class TraitBuilder {
    static final Map<ResourceLocation, TraitBuilder> ALL = new LinkedHashMap<>();

    private static final List<String> STATS = List.of("durability", "mining_speed", "attack_damage", "attack_speed");
    private static final Map<String, String> VANILLA_HEADS = new LinkedHashMap<>();

    static {
        VANILLA_HEADS.put("minecraft:bogged", "minecraft:skeleton_skull");
        VANILLA_HEADS.put("minecraft:creeper", "minecraft:creeper_head");
        VANILLA_HEADS.put("minecraft:drowned", "minecraft:zombie_head");
        VANILLA_HEADS.put("minecraft:ender_dragon", "minecraft:dragon_head");
        VANILLA_HEADS.put("minecraft:husk", "minecraft:zombie_head");
        VANILLA_HEADS.put("minecraft:piglin", "minecraft:piglin_head");
        VANILLA_HEADS.put("minecraft:piglin_brute", "minecraft:piglin_head");
        VANILLA_HEADS.put("minecraft:skeleton", "minecraft:skeleton_skull");
        VANILLA_HEADS.put("minecraft:stray", "minecraft:skeleton_skull");
        VANILLA_HEADS.put("minecraft:wither_skeleton", "minecraft:wither_skeleton_skull");
        VANILLA_HEADS.put("minecraft:zombie", "minecraft:zombie_head");
        VANILLA_HEADS.put("minecraft:zombie_villager", "minecraft:zombie_head");
    }

    public final ResourceLocation id;
    private int maxLevel = 1;
    private final JsonArray effects = new JsonArray();
    private String name;
    private String langKey;
    private String description;
    private String descriptionLangKey;

    public TraitBuilder(ResourceLocation id) {
        this.id = id;
    }

    public TraitBuilder maxLevel(int level) {
        this.maxLevel = Math.max(1, level);
        return this;
    }

    public TraitBuilder name(String name) {
        this.name = name;
        return this;
    }

    public TraitBuilder lang(String key) {
        this.langKey = key;
        return this;
    }

    public TraitBuilder description(String description) {
        this.description = description;
        return this;
    }

    public TraitBuilder descriptionLang(String key) {
        this.descriptionLangKey = key;
        return this;
    }

    private String stat(String stat) {
        String value = stat.toLowerCase(Locale.ROOT);

        if (!STATS.contains(value)) {
            HephaestusJson.error("Trait '" + id + "': unknown stat '" + stat + "', expected one of " + STATS + "; using durability");
            return "durability";
        }

        return value;
    }

    public TraitBuilder statAdd(String stat, Object amount) {
        TraitEffectBuilder effect = new TraitEffectBuilder("stat_add");
        effect.set("stat", stat(stat));
        effect.amount(amount);
        effects.add(effect.json());
        return this;
    }

    public TraitBuilder statMultiply(String stat, Object amount) {
        TraitEffectBuilder effect = new TraitEffectBuilder("stat_multiply");
        effect.set("stat", stat(stat));
        effect.amount(amount);
        effects.add(effect.json());
        return this;
    }

    public TraitBuilder breakSpeed(Object amount) {
        return breakSpeed(amount, e -> {
        });
    }

    public TraitBuilder breakSpeed(Object amount, Consumer<TraitEffectBuilder> options) {
        return scaled("break_speed", amount, options);
    }

    public TraitBuilder bonusDamage(Object amount) {
        return bonusDamage(amount, e -> {
        });
    }

    public TraitBuilder bonusDamage(Object amount, Consumer<TraitEffectBuilder> options) {
        return scaled("bonus_damage", amount, options);
    }

    private TraitBuilder scaled(String type, Object amount, Consumer<TraitEffectBuilder> options) {
        TraitEffectBuilder effect = new TraitEffectBuilder(type);
        effect.amount(amount);
        accept(options, effect);
        effects.add(effect.json());
        return this;
    }

    public TraitBuilder repairOverTime(int interval) {
        return repairOverTime(interval, 1, false);
    }

    public TraitBuilder repairOverTime(int interval, Object amount) {
        return repairOverTime(interval, amount, false);
    }

    public TraitBuilder repairOverTime(int interval, Object amount, boolean whileBroken) {
        TraitEffectBuilder effect = new TraitEffectBuilder("repair_over_time");
        effect.set("interval", Math.max(1, interval));
        effect.amount(amount);
        effect.set("while_broken", whileBroken);
        effects.add(effect.json());
        return this;
    }

    public TraitBuilder pullItems(int interval, Object radius, Object strength) {
        return pullItems(interval, radius, strength, e -> {
        });
    }

    public TraitBuilder pullItems(int interval, Object radius, Object strength, Consumer<TraitEffectBuilder> options) {
        TraitEffectBuilder effect = new TraitEffectBuilder("pull_items");
        effect.set("interval", Math.max(1, interval));
        effect.set("radius", HephaestusJson.levelValue(radius));
        effect.set("strength", HephaestusJson.levelValue(strength));
        effect.condition("equipped", "hand");
        accept(options, effect);
        effects.add(effect.json());
        return this;
    }

    public TraitBuilder behead(Object chance) {
        return behead(chance, VANILLA_HEADS);
    }

    public TraitBuilder behead(Object chance, Map<String, String> heads) {
        TraitEffectBuilder effect = new TraitEffectBuilder("behead");
        effect.set("chance", HephaestusJson.levelValue(chance));
        effect.set("heads", heads);
        effects.add(effect.json());
        return this;
    }

    public TraitBuilder behead(Object chance, String... entityHeadPairs) {
        if (entityHeadPairs.length == 0) {
            return behead(chance);
        }

        if (entityHeadPairs.length % 2 != 0) {
            HephaestusJson.error("Trait '" + id + "': behead needs entity / head pairs, the last entity '"
                + entityHeadPairs[entityHeadPairs.length - 1] + "' has no head and is skipped");
        }

        Map<String, String> heads = new LinkedHashMap<>();

        for (int i = 0; i + 1 < entityHeadPairs.length; i += 2) {
            heads.put(entityHeadPairs[i], entityHeadPairs[i + 1]);
        }

        return behead(chance, heads);
    }

    public TraitBuilder indestructible() {
        effects.add(new TraitEffectBuilder("indestructible").json());
        return this;
    }

    public TraitBuilder effect(String type, Consumer<TraitEffectBuilder> options) {
        TraitEffectBuilder effect = new TraitEffectBuilder(type);
        accept(options, effect);
        effects.add(effect.json());
        return this;
    }

    public TraitBuilder effectJson(Map<String, Object> effect) {
        JsonElement json = HephaestusJson.toJson(effect);

        if (json.isJsonObject() && json.getAsJsonObject().has("type")) {
            effects.add(json);
        } else {
            HephaestusJson.error("Trait '" + id + "': effectJson needs an object with a 'type'");
        }

        return this;
    }

    private void accept(Consumer<TraitEffectBuilder> options, TraitEffectBuilder effect) {
        try {
            options.accept(effect);
        } catch (Exception ex) {
            HephaestusJson.error("Trait '" + id + "': error in effect options", ex);
        }
    }

    @HideFromJS
    public void generate(KubeDataGenerator generator) {
        JsonObject json = new JsonObject();
        json.addProperty("max_level", maxLevel);
        json.add("effects", effects.deepCopy());
        generator.json(id.withPath("hephaestus_tools/traits/" + id.getPath()), json);
    }

    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        String key = id.toLanguageKey("trait");
        ToolsLang.add(event, id.getNamespace(), key, langKey, name, ToolsLang.titleCase(id.getPath()));
        ToolsLang.add(event, id.getNamespace(), key + ".desc", descriptionLangKey, description, ToolsLang.titleCase(id.getPath()) + " trait.");
    }
}
