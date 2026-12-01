package nadiendev.kjsinfinityextras.compat.apotheosis.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public class RarityBuilder extends WeightedBuilder {
    private String color = "#FFFFFF";
    private String material = "apotheosis:gem_dust";
    private final JsonArray rules = new JsonArray();
    private int sortIndex = -1;
    private String invaderSound;
    private String displayName;

    public RarityBuilder(ResourceLocation id) {
        super(id, 100);
    }

    @Override
    public String folder() {
        return "rarities";
    }

    @Override
    protected String type() {
        return "apotheosis:rarity";
    }

    public RarityBuilder color(Object color) {
        if (color instanceof Number number) {
            this.color = String.format(Locale.ROOT, "#%06X", number.intValue() & 0xFFFFFF);
        } else {
            this.color = String.valueOf(color);
        }

        return this;
    }

    public RarityBuilder material(String item) {
        this.material = ns(item, "minecraft");
        return this;
    }

    public RarityBuilder sortIndex(int index) {
        this.sortIndex = index;
        return this;
    }

    public RarityBuilder invaderSound(String sound) {
        this.invaderSound = ns(sound, "minecraft");
        return this;
    }

    public RarityBuilder displayName(String name) {
        this.displayName = name;
        return this;
    }

    public RarityBuilder affix(String affixType) {
        rules.add(affixRule(affixType));
        return this;
    }

    public RarityBuilder chancedAffix(float chance, String affixType) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "apotheosis:chanced");
        json.addProperty("chance", chance);
        json.add("rule", affixRule(affixType));
        rules.add(json);
        return this;
    }

    public RarityBuilder sockets(int min, int max) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "apotheosis:socket");
        json.addProperty("min", min);
        json.addProperty("max", max);
        rules.add(json);
        return this;
    }

    public RarityBuilder durability(float min, float max) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "apotheosis:durability");
        json.addProperty("min", min);
        json.addProperty("max", max);
        rules.add(json);
        return this;
    }

    public RarityBuilder componentRule(Context cx, String component, Object value) {
        JsonObject rule = null;

        if (!rules.isEmpty() && rules.get(rules.size() - 1) instanceof JsonObject last
            && "apotheosis:component".equals(last.has("type") ? last.get("type").getAsString() : null)
            && last.get("components") instanceof JsonObject) {
            rule = last;
        }

        if (rule == null) {
            rule = new JsonObject();
            rule.addProperty("type", "apotheosis:component");
            rule.add("components", new JsonObject());
            rules.add(rule);
        }

        rule.getAsJsonObject("components").add(ns(component, "minecraft"), element(cx, value));
        return this;
    }

    public RarityBuilder rule(Context cx, Object rule) {
        rules.add(element(cx, rule));
        return this;
    }

    @Override
    protected void write(JsonObject json) {
        if (rules.isEmpty()) {
            throw new IllegalStateException("Rarity '" + id + "' has no rules, call affix(...) / sockets(...) / rule(...)");
        }

        json.addProperty("color", color);
        json.addProperty("material", material);
        writeWeights(json);
        json.add("rules", rules.deepCopy());

        if (sortIndex >= 0) {
            json.addProperty("sort_index", sortIndex);
        }

        if (invaderSound != null) {
            json.addProperty("invader_sound", invaderSound);
        }
    }

    @Override
    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        if (displayName != null) {
            event.add(id.getNamespace(), "rarity." + id, displayName);
        }
    }

    private static JsonObject affixRule(String affixType) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "apotheosis:affix");
        json.addProperty("affix_type", affixType.toLowerCase(Locale.ROOT));
        return json;
    }
}
