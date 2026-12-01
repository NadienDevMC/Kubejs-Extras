package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public class AffixBuilder extends WeightedBuilder {
    private String type;
    private String affixType;
    private final Set<String> exclusive = new LinkedHashSet<>();
    private final Set<String> categories = new LinkedHashSet<>();
    private final JsonObject values = new JsonObject();
    private final JsonObject fields = new JsonObject();
    private String displayName;
    private String suffix;

    public AffixBuilder(ResourceLocation id) {
        super(id, 25);
        quality(0.1F);
    }

    @Override
    public String folder() {
        return "affixes";
    }

    @Override
    protected String type() {
        return type;
    }

    public AffixBuilder type(String type) {
        this.type = ns(type, "apotheosis");
        return this;
    }

    public AffixBuilder attribute(String attribute, String operation) {
        type("apotheosis:attribute");
        fields.addProperty("attribute", ns(attribute, "minecraft"));
        fields.addProperty("operation", operation.toLowerCase(Locale.ROOT));
        return this;
    }

    public AffixBuilder mobEffect(String effect, String target) {
        type("apotheosis:mob_effect");
        fields.addProperty("mob_effect", ns(effect, "minecraft"));
        fields.addProperty("target", target.toLowerCase(Locale.ROOT));
        return this;
    }

    public AffixBuilder damageReduction(String damageType) {
        type("apotheosis:damage_reduction");
        fields.addProperty("damage_type", damageType.toLowerCase(Locale.ROOT));
        return this;
    }

    public AffixBuilder enchantment(String enchantment, String mode) {
        type("apotheosis:enchantment");
        fields.addProperty("enchantment", ns(enchantment, "minecraft"));
        fields.addProperty("mode", mode.toLowerCase(Locale.ROOT));
        return this;
    }

    public AffixBuilder enchantment(String enchantment) {
        return enchantment(enchantment, "single");
    }

    public AffixBuilder affixType(String affixType) {
        this.affixType = affixType.toLowerCase(Locale.ROOT);
        return this;
    }

    public AffixBuilder categories(String... categories) {
        for (String category : categories) {
            this.categories.add(ns(category, "apotheosis"));
        }

        return this;
    }

    public AffixBuilder exclusiveWith(String... affixes) {
        for (String affix : affixes) {
            exclusive.add(ns(affix, "apotheosis"));
        }

        return this;
    }

    public AffixBuilder value(String rarity, double min, double max, double step) {
        values.add(ns(rarity, "apotheosis"), step(min, max, step));
        return this;
    }

    public AffixBuilder value(String rarity, double min, double max) {
        return value(rarity, min, max, 0);
    }

    public AffixBuilder value(String rarity, double value) {
        return value(rarity, value, value, 0);
    }

    public AffixBuilder effectValue(String rarity, int minDuration, int maxDuration, int amplifier, int cooldown) {
        JsonObject json = new JsonObject();
        json.add("duration", step(minDuration, maxDuration, 0));
        json.addProperty("amplifier", amplifier);

        if (cooldown > 0) {
            json.addProperty("cooldown", cooldown);
        }

        values.add(ns(rarity, "apotheosis"), json);
        return this;
    }

    public AffixBuilder effectValue(String rarity, int minDuration, int maxDuration, int amplifier) {
        return effectValue(rarity, minDuration, maxDuration, amplifier, 0);
    }

    public AffixBuilder stacking(int limit) {
        fields.addProperty("stack_on_reapply", true);
        fields.addProperty("stacking_limit", limit);
        return this;
    }

    public AffixBuilder displayName(String name) {
        this.displayName = name;
        return this;
    }

    public AffixBuilder suffix(String suffix) {
        this.suffix = suffix;
        return this;
    }

    @Override
    protected void write(JsonObject json) {
        if (type == null) {
            throw new IllegalStateException("Affix '" + id + "' has no type, call attribute(...), mobEffect(...), damageReduction(...), enchantment(...) or type(...)");
        }

        JsonObject definition = new JsonObject();
        definition.addProperty("affix_type", affixType != null ? affixType : "apotheosis:attribute".equals(type) ? "stat" : "basic_effect");
        definition.add("exclusive_set", array(exclusive));
        definition.add("weights", weightsJson());
        json.add("definition", definition);
        fields.entrySet().forEach(e -> json.add(e.getKey(), e.getValue().deepCopy()));

        if (!values.isEmpty()) {
            json.add("values", values.deepCopy());
        }

        boolean known = type.equals("apotheosis:attribute") || type.equals("apotheosis:mob_effect")
            || type.equals("apotheosis:damage_reduction") || type.equals("apotheosis:enchantment");

        if (known || !categories.isEmpty()) {
            json.add("apotheosis:mob_effect".equals(type) ? "types" : "categories", array(categories));
        }
    }

    @Override
    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        if (displayName != null) {
            event.add(id.getNamespace(), "affix." + id, displayName);
        }

        if (suffix != null) {
            event.add(id.getNamespace(), "affix." + id + ".suffix", suffix);
        }
    }
}
