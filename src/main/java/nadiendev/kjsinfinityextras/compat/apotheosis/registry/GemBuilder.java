package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public class GemBuilder extends WeightedBuilder {
    public static final List<String> PURITIES = List.of("cracked", "chipped", "flawed", "normal", "flawless", "perfect");
    public static final List<String> CATEGORIES = List.of("helmet", "chestplate", "leggings", "boots", "shield", "melee_weapon", "trident", "bow", "breaker", "shears");
    static final Map<String, List<String>> PRESET_CLASSES = new LinkedHashMap<>();

    static {
        PRESET_CLASSES.put("armor", List.of("helmet", "chestplate", "leggings", "boots"));
        PRESET_CLASSES.put("core_armor", List.of("chestplate", "leggings"));
        PRESET_CLASSES.put("lower_armor", List.of("leggings", "boots"));
        PRESET_CLASSES.put("light_weapon", List.of("melee_weapon", "trident"));
        PRESET_CLASSES.put("ranged_weapon", List.of("bow", "trident"));
        PRESET_CLASSES.put("tools", List.of("breaker", "shears"));
        PRESET_CLASSES.put("weapon_or_tool", List.of("melee_weapon", "trident", "bow", "breaker"));
        PRESET_CLASSES.put("weapons", List.of("melee_weapon", "trident", "bow"));
        PRESET_CLASSES.put("anything", CATEGORIES);
    }

    private final Map<String, List<String>> classes = new LinkedHashMap<>();
    private final JsonArray bonuses = new JsonArray();
    private String minPurity;
    private boolean unique;
    private String displayName;
    private String texture;

    public GemBuilder(ResourceLocation id) {
        super(id, 50);
    }

    @Override
    public String folder() {
        return "gems";
    }

    @Override
    protected String type() {
        return "apotheosis:gem";
    }

    public GemBuilder minPurity(String purity) {
        this.minPurity = purity(purity);
        return this;
    }

    public GemBuilder unique(boolean unique) {
        this.unique = unique;
        return this;
    }

    public GemBuilder unique() {
        return unique(true);
    }

    public GemBuilder displayName(String name) {
        this.displayName = name;
        return this;
    }

    public GemBuilder texture(String texture) {
        this.texture = texture;
        return this;
    }

    public GemBuilder gemClass(String key, String... categories) {
        classes.put(key, List.of(categories));
        return this;
    }

    public GemBuilder attribute(Context cx, String gemClass, String attribute, String operation, Object values) {
        JsonObject bonus = newBonus("apotheosis:attribute", gemClass);
        bonus.addProperty("attribute", ns(attribute, "minecraft"));
        bonus.addProperty("operation", operation.toLowerCase(Locale.ROOT));
        bonus.add("values", purityValues(cx, values));
        return add(bonus);
    }

    public GemBuilder multiAttribute(String gemClass, String desc, Consumer<MultiAttribute> modifiers) {
        MultiAttribute multi = new MultiAttribute();
        modifiers.accept(multi);
        JsonObject bonus = newBonus("apotheosis:multi_attribute", gemClass);
        bonus.addProperty("desc", desc);
        bonus.add("modifiers", multi.modifiers);
        return add(bonus);
    }

    public GemBuilder durability(Context cx, String gemClass, Object values) {
        JsonObject bonus = newBonus("apotheosis:durability", gemClass);
        bonus.add("values", purityValues(cx, values));
        return add(bonus);
    }

    public GemBuilder damageReduction(Context cx, String gemClass, String damageType, Object values) {
        JsonObject bonus = newBonus("apotheosis:damage_reduction", gemClass);
        bonus.addProperty("damage_type", damageType.toLowerCase(Locale.ROOT));
        bonus.add("values", purityValues(cx, values));
        return add(bonus);
    }

    public GemBuilder enchantment(Context cx, String gemClass, String enchantment, String mode, Object values) {
        JsonObject bonus = newBonus("apotheosis:enchantment", gemClass);
        bonus.addProperty("enchantment", ns(enchantment, "minecraft"));
        bonus.addProperty("mode", mode.toLowerCase(Locale.ROOT));
        bonus.add("values", purityValues(cx, values));
        return add(bonus);
    }

    public GemBuilder enchantment(Context cx, String gemClass, String enchantment, Object values) {
        return enchantment(cx, gemClass, enchantment, "single", values);
    }

    public GemBuilder mobEffect(String gemClass, String effect, String target, Consumer<MobEffect> values) {
        MobEffect data = new MobEffect();
        values.accept(data);
        JsonObject bonus = newBonus("apotheosis:mob_effect", gemClass);
        bonus.addProperty("mob_effect", ns(effect, "minecraft"));
        bonus.addProperty("target", target.toLowerCase(Locale.ROOT));
        bonus.add("values", data.values);

        if (data.stackOnReapply) {
            bonus.addProperty("stack_on_reapply", true);
        }

        if (data.stackingLimit > 0) {
            bonus.addProperty("stacking_limit", data.stackingLimit);
        }

        return add(bonus);
    }

    public GemBuilder allStats(Context cx, String gemClass, String operation, Object values, String... attributes) {
        JsonObject bonus = newBonus("apotheosis:all_stats", gemClass);
        bonus.addProperty("operation", operation.toLowerCase(Locale.ROOT));
        bonus.add("values", purityValues(cx, values));
        List<String> attrs = new ArrayList<>();

        for (String attribute : attributes) {
            attrs.add(ns(attribute, "minecraft"));
        }

        bonus.add("attributes", array(attrs));
        return add(bonus);
    }

    public GemBuilder bonus(Context cx, String type, String gemClass, Object fields) {
        JsonObject bonus = gemClass == null ? new JsonObject() : newBonus(ns(type, "apotheosis"), gemClass);
        bonus.addProperty("type", ns(type, "apotheosis"));

        if (fields != null && element(cx, fields) instanceof JsonObject object) {
            object.entrySet().forEach(e -> bonus.add(e.getKey(), e.getValue().deepCopy()));
        }

        return add(bonus);
    }

    public GemBuilder bonus(String type, String gemClass) {
        JsonObject bonus = gemClass == null ? new JsonObject() : newBonus(ns(type, "apotheosis"), gemClass);
        bonus.addProperty("type", ns(type, "apotheosis"));
        return add(bonus);
    }

    public GemBuilder bonusField(Context cx, String key, Object value) {
        JsonObject last = lastBonus("bonusField");

        if (last != null) {
            last.add(key, element(cx, value));
        }

        return this;
    }

    public GemBuilder bonusValue(Context cx, String purity, String key, Object value) {
        JsonObject last = lastBonus("bonusValue");

        if (last == null) {
            return this;
        }

        if (!PURITIES.contains(purity.toLowerCase(Locale.ROOT))) {
            ConsoleJS.STARTUP.error("Gem '" + id + "': unknown purity '" + purity + "' in bonusValue, expected one of " + PURITIES);
            return this;
        }

        JsonObject values = last.get("values") instanceof JsonObject o ? o : new JsonObject();
        last.add("values", values);
        String p = purity.toLowerCase(Locale.ROOT);
        JsonObject entry = values.get(p) instanceof JsonObject o ? o : new JsonObject();
        values.add(p, entry);
        entry.add(key, element(cx, value));
        return this;
    }

    private JsonObject lastBonus(String method) {
        if (bonuses.isEmpty() || !(bonuses.get(bonuses.size() - 1) instanceof JsonObject last)) {
            ConsoleJS.STARTUP.error("Gem '" + id + "': " + method + "(...) needs a bonus added before it");
            return null;
        }

        return last;
    }

    @Override
    protected void write(JsonObject json) {
        if (bonuses.isEmpty()) {
            throw new IllegalStateException("Gem '" + id + "' has no bonuses");
        }

        writeWeights(json);
        writeConstraints(json);

        if (minPurity != null) {
            json.addProperty("min_purity", minPurity);
        }

        json.add("bonuses", bonuses.deepCopy());

        if (unique) {
            json.addProperty("unique", true);
        }
    }

    @Override
    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        if (displayName != null) {
            event.add("apotheosis", "item.apotheosis.gem." + id, displayName);
        }
    }

    @Override
    @HideFromJS
    public void generateAssets(KubeAssetGenerator generator) {
        if (texture != null) {
            generator.itemModel(ResourceLocation.fromNamespaceAndPath("apotheosis", "gems/" + id.getPath()), model -> {
                model.parent(KubeAssetGenerator.GENERATED_ITEM_MODEL);
                model.texture("layer0", texture);
            });
        }
    }

    private GemBuilder add(JsonObject bonus) {
        bonuses.add(bonus);
        return this;
    }

    private JsonObject newBonus(String type, String gemClass) {
        JsonObject bonus = new JsonObject();
        bonus.addProperty("type", type);
        bonus.add("gem_class", gemClassJson(gemClass));
        return bonus;
    }

    private JsonElement gemClassJson(String gemClass) {
        List<String> custom = classes.get(gemClass);

        if (custom == null && !classes.containsKey(gemClass)) {
            custom = PRESET_CLASSES.get(gemClass);
        }

        if (custom != null) {
            JsonObject json = new JsonObject();
            json.addProperty("key", gemClass);
            List<String> types = new ArrayList<>();

            for (String category : custom) {
                types.add(ns(category, "apotheosis"));
            }

            json.add("types", array(types));
            return json;
        }

        return new JsonPrimitive(ns(gemClass, "apotheosis"));
    }

    static String purity(String purity) {
        String p = purity.toLowerCase(Locale.ROOT);

        if (!PURITIES.contains(p)) {
            throw new IllegalArgumentException("Unknown purity '" + purity + "', expected one of " + PURITIES);
        }

        return p;
    }

    static JsonObject purityValues(Context cx, Object values) {
        JsonElement json = element(cx, values);
        JsonObject out = new JsonObject();

        if (json instanceof JsonObject object) {
            object.entrySet().forEach(e -> out.add(purity(e.getKey()), e.getValue()));
        } else if (json instanceof JsonArray array) {
            for (int i = 0; i < array.size() && i < PURITIES.size(); i++) {
                if (!array.get(i).isJsonNull()) {
                    out.add(PURITIES.get(i), array.get(i));
                }
            }
        } else if (json instanceof JsonPrimitive primitive) {
            PURITIES.forEach(p -> out.add(p, primitive));
        } else {
            throw new IllegalArgumentException("Invalid purity values " + values);
        }

        return out;
    }

    public static class MultiAttribute {
        private final JsonArray modifiers = new JsonArray();

        public MultiAttribute modifier(Context cx, String attribute, String operation, Object values) {
            JsonObject json = new JsonObject();
            json.addProperty("attribute", ns(attribute, "minecraft"));
            json.addProperty("operation", operation.toLowerCase(Locale.ROOT));
            json.add("values", purityValues(cx, values));
            modifiers.add(json);
            return this;
        }
    }

    public static class MobEffect {
        private final JsonObject values = new JsonObject();
        private boolean stackOnReapply;
        private int stackingLimit;

        public MobEffect value(String purity, int duration, int amplifier, int cooldown) {
            JsonObject json = new JsonObject();
            json.addProperty("duration", duration);
            json.addProperty("amplifier", amplifier);

            if (cooldown > 0) {
                json.addProperty("cooldown", cooldown);
            }

            values.add(purity(purity), json);
            return this;
        }

        public MobEffect value(String purity, int duration, int amplifier) {
            return value(purity, duration, amplifier, 0);
        }

        public MobEffect stacking(int limit) {
            this.stackOnReapply = true;
            this.stackingLimit = limit;
            return this;
        }
    }
}
