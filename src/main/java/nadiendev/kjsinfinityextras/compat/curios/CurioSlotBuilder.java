package nadiendev.kjsinfinityextras.compat.curios;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotResult;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;

public class CurioSlotBuilder {
    private static final List<String> OPERATIONS = List.of("SET", "ADD", "REMOVE");
    private static final List<String> DROP_RULES = List.of("DEFAULT", "ALWAYS_DROP", "ALWAYS_KEEP", "DESTROY");

    public final ResourceLocation id;
    public final String identifier;
    private final boolean isNew;

    private Integer size;
    private String operation;
    private Integer order;
    private ResourceLocation icon;
    private String dropRule;
    private Boolean addCosmetic;
    private Boolean renderToggle;
    private Boolean useNativeGui;
    private Set<ResourceLocation> validators;
    private boolean replace;
    private String langKey;
    private String name;
    private Set<String> entities;
    private final Set<String> items = new LinkedHashSet<>();
    private Predicate<SlotResult> predicate;

    public CurioSlotBuilder(ResourceLocation id, boolean isNew) {
        this.id = id;
        this.identifier = id.getPath();
        this.isNew = isNew;
    }

    public CurioSlotBuilder size(int size) {
        return size(size, "SET");
    }

    public CurioSlotBuilder addSize(int amount) {
        return size(amount, "ADD");
    }

    public CurioSlotBuilder removeSize(int amount) {
        return size(amount, "REMOVE");
    }

    public CurioSlotBuilder size(int size, String operation) {
        String op = operation == null ? "SET" : operation.toUpperCase(Locale.ROOT);

        if (size < 0) {
            error("size must be 0 or more, got " + size);
        } else if (!OPERATIONS.contains(op)) {
            error("unknown size operation '" + operation + "', expected one of " + OPERATIONS);
        } else {
            this.size = size;
            this.operation = op;
        }

        return this;
    }

    public CurioSlotBuilder order(int order) {
        this.order = order;
        return this;
    }

    public CurioSlotBuilder icon(String icon) {
        ResourceLocation location = icon == null ? null : ResourceLocation.tryParse(icon);

        if (location == null) {
            error("invalid icon '" + icon + "'");
        } else {
            this.icon = location;
        }

        return this;
    }

    public CurioSlotBuilder dropRule(String rule) {
        String value = rule == null ? "" : rule.toUpperCase(Locale.ROOT);
        value = switch (value) {
            case "KEEP" -> "ALWAYS_KEEP";
            case "DROP" -> "ALWAYS_DROP";
            default -> value;
        };

        if (!DROP_RULES.contains(value)) {
            error("unknown drop rule '" + rule + "', expected one of " + DROP_RULES + " (or KEEP / DROP)");
        } else {
            this.dropRule = value;
        }

        return this;
    }

    public CurioSlotBuilder addCosmetic(boolean addCosmetic) {
        this.addCosmetic = addCosmetic;
        return this;
    }

    public CurioSlotBuilder addCosmetic() {
        return addCosmetic(true);
    }

    public CurioSlotBuilder renderToggle(boolean renderToggle) {
        this.renderToggle = renderToggle;
        return this;
    }

    public CurioSlotBuilder useNativeGui(boolean useNativeGui) {
        this.useNativeGui = useNativeGui;
        return this;
    }

    public CurioSlotBuilder validator(String... ids) {
        if (ids == null) {
            return this;
        }

        for (String validator : ids) {
            ResourceLocation location = validator == null ? null : ResourceLocation.tryParse(validator);

            if (location == null) {
                error("invalid validator id '" + validator + "'");
            } else {
                if (validators == null) {
                    validators = new LinkedHashSet<>();
                }

                validators.add(location);
            }
        }

        return this;
    }

    public CurioSlotBuilder predicate(Predicate<SlotResult> predicate) {
        if (predicate == null) {
            error("predicate() needs a function");
            return this;
        }

        this.predicate = predicate;

        if (validators == null) {
            validators = new LinkedHashSet<>();
            validators.add(ResourceLocation.fromNamespaceAndPath("curios", "tag"));
        }

        validators.add(predicateId());
        return this;
    }

    public CurioSlotBuilder replace() {
        this.replace = true;
        return this;
    }

    public CurioSlotBuilder entities(String... ids) {
        if (entities == null) {
            entities = new LinkedHashSet<>();
        }

        if (ids != null) {
            for (String entity : ids) {
                if (entity == null || ResourceLocation.tryParse(entity.startsWith("#") ? entity.substring(1) : entity) == null) {
                    error("invalid entity id '" + entity + "'");
                } else {
                    entities.add(entity);
                }
            }
        }

        return this;
    }

    public CurioSlotBuilder player() {
        if (entities == null) {
            entities = new LinkedHashSet<>();
        }

        entities.add("minecraft:player");
        return this;
    }

    public CurioSlotBuilder items(String... ids) {
        if (ids != null) {
            for (String item : ids) {
                if (item == null || ResourceLocation.tryParse(item.startsWith("#") ? item.substring(1) : item) == null) {
                    error("invalid item id '" + item + "'");
                } else {
                    items.add(item);
                }
            }
        }

        return this;
    }

    public CurioSlotBuilder lang(String key) {
        this.langKey = key;
        return this;
    }

    public CurioSlotBuilder name(Component name) {
        String key = ScriptLang.translationKey(name);

        if (key != null) {
            this.langKey = key;
        } else if (name != null) {
            this.name = name.getString();
        }

        return this;
    }

    public CurioSlotBuilder displayName(Component name) {
        return name(name);
    }

    @HideFromJS
    public boolean isNew() {
        return isNew;
    }

    @HideFromJS
    public ResourceLocation predicateId() {
        return ResourceLocation.fromNamespaceAndPath("kjsinfinityextras", "slot/" + identifier);
    }

    @HideFromJS
    @Nullable
    public Predicate<SlotResult> getPredicate() {
        return predicate;
    }

    @HideFromJS
    @Nullable
    public ResourceLocation iconOrDefault() {
        if (icon != null) {
            return icon;
        }

        return isNew ? ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "slot/" + identifier) : null;
    }

    @HideFromJS
    public Set<String> entitiesOrDefault() {
        if (entities != null) {
            return entities;
        }

        return isNew ? Set.of("minecraft:player") : Set.of();
    }

    @HideFromJS
    public Set<String> items() {
        return items;
    }

    @HideFromJS
    public JsonObject toJson() {
        JsonObject json = new JsonObject();

        if (replace) {
            json.addProperty("replace", true);
        }

        if (order != null) {
            json.addProperty("order", order);
        }

        if (size != null) {
            json.addProperty("size", size);
            json.addProperty("operation", operation);
        }

        ResourceLocation slotIcon = iconOrDefault();

        if (slotIcon != null) {
            json.addProperty("icon", slotIcon.toString());
        }

        if (dropRule != null) {
            json.addProperty("drop_rule", dropRule);
        }

        if (addCosmetic != null) {
            json.addProperty("add_cosmetic", addCosmetic);
        }

        if (renderToggle != null) {
            json.addProperty("render_toggle", renderToggle);
        }

        if (useNativeGui != null) {
            json.addProperty("use_native_gui", useNativeGui);
        }

        if (validators != null) {
            JsonArray array = new JsonArray();
            validators.forEach(v -> array.add(v.toString()));
            json.add("validators", array);
        }

        return json;
    }

    @HideFromJS
    public void generateLang(LangKubeEvent event) {
        boolean owned = isNew && ScriptLang.ownsNamespace(id.getNamespace()) || name != null;
        String fallback = name != null ? name : ScriptLang.titleCase(identifier);
        String modifiersKey = "curios.modifiers." + identifier;

        String identifierKey = "curios.identifier." + identifier;

        if (langKey != null) {
            event.add("kubejs", modifiersKey, "When worn as " + fallback.toLowerCase(Locale.ROOT) + ":");
            ScriptLang.generateFixed(event, "kubejs", modifiersKey, langKey + ".modifiers", null, identifier);
            ScriptLang.generateFixed(event, "kubejs", identifierKey, langKey, name, identifier);
        } else if (owned) {
            event.add("kubejs", modifiersKey, "When worn as " + fallback.toLowerCase(Locale.ROOT) + ":");
            event.add("kubejs", identifierKey, fallback);
        }
    }

    private void error(String message) {
        ConsoleJS.STARTUP.error("CuriosEvents.registry('slots'): slot '" + identifier + "': " + message);
    }

    static String slotIdentifier(String id) {
        String clean = id.trim();
        int colon = clean.indexOf(':');
        return colon >= 0 ? clean.substring(colon + 1) : clean;
    }
}
