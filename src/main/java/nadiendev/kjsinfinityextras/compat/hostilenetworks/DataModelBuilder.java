package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class DataModelBuilder {
    public final transient ResourceLocation id;

    private String name;
    private String nameKey;
    private String nameColor = "#FFFFFF";
    private String displayNbt;
    private Float displayScale;
    private Float displayX;
    private Float displayY;
    private Float displayZ;
    private int simCost = 256;
    private String input = "hostilenetworks:prediction_matrix";
    private JsonObject baseDrop = HnnJson.stack("hostilenetworks:overworld_prediction");
    private String trivia;
    private String triviaKey;
    private final List<JsonObject> fabDrops = new ArrayList<>();
    private final Map<String, Integer> requiredData = new LinkedHashMap<>();
    private final Map<String, Integer> dataGained = new LinkedHashMap<>();
    private Boolean attunable;
    private JsonElement attunementPredicate;

    protected DataModelBuilder(ResourceLocation id) {
        this.id = id;
    }

    public DataModelBuilder name(String name) {
        this.name = name;
        this.nameKey = null;
        return this;
    }

    public DataModelBuilder nameKey(String key) {
        this.nameKey = key;
        this.name = null;
        return this;
    }

    public DataModelBuilder lang(String key) {
        return nameKey(key);
    }

    public DataModelBuilder color(Object color) {
        this.nameColor = HnnJson.color(color);
        return this;
    }

    public DataModelBuilder nameColor(Object color) {
        return color(color);
    }

    public DataModelBuilder simCost(int fePerTick) {
        if (fePerTick < 0 || fePerTick > 107374182) {
            throw new IllegalArgumentException("Data model '" + id + "': simCost must be 0-107374182");
        }

        this.simCost = fePerTick;
        return this;
    }

    public DataModelBuilder input(String itemOrTag) {
        this.input = itemOrTag;
        return this;
    }

    public DataModelBuilder baseDrop(String item, int count) {
        this.baseDrop = HnnJson.stack(item, count, false);
        return this;
    }

    public DataModelBuilder baseDrop(String item) {
        this.baseDrop = HnnJson.stack(item);
        return this;
    }

    public DataModelBuilder trivia(String text) {
        this.trivia = text;
        this.triviaKey = null;
        return this;
    }

    public DataModelBuilder triviaKey(String key) {
        this.triviaKey = key;
        this.trivia = null;
        return this;
    }

    public DataModelBuilder triviaLang(String key) {
        return triviaKey(key);
    }

    public DataModelBuilder fabDrop(String item, int count) {
        fabDrops.add(HnnJson.stack(item, count, false));
        return this;
    }

    public DataModelBuilder fabDrop(String item) {
        fabDrops.add(HnnJson.stack(item));
        return this;
    }

    public DataModelBuilder optionalFabDrop(String item, int count) {
        fabDrops.add(HnnJson.stack(item, count, true));
        return this;
    }

    public DataModelBuilder optionalFabDrop(String item) {
        return optionalFabDrop(item, 1);
    }

    public DataModelBuilder fabDrops(String... items) {
        for (String item : items) {
            fabDrop(item);
        }

        return this;
    }

    public DataModelBuilder requiredData(String tier, int amount) {
        requiredData.put(HnnJson.tierKey(tier), Math.max(0, amount));
        return this;
    }

    public DataModelBuilder dataGained(String tier, int amount) {
        dataGained.put(HnnJson.tierKey(tier), Math.max(0, amount));
        return this;
    }

    public DataModelBuilder displayScale(float scale) {
        this.displayScale = scale;
        return this;
    }

    public DataModelBuilder displayOffset(float x, float y, float z) {
        this.displayX = x;
        this.displayY = y;
        this.displayZ = z;
        return this;
    }

    public DataModelBuilder displayNbt(String snbt) {
        this.displayNbt = snbt;
        return this;
    }

    public DataModelBuilder attunement(Object predicate) {
        this.attunementPredicate = HnnJson.toJson(predicate);

        if (attunable == null) {
            attunable = true;
        }

        return this;
    }

    public DataModelBuilder attunementField(String key, Object value) {
        attunementObject().add(key, HnnJson.toJson(value));
        return this;
    }

    public DataModelBuilder attunementFlag(String flag, boolean value) {
        JsonObject predicate = attunementObject();
        JsonObject flags = predicate.get("flags") instanceof JsonObject o ? o : new JsonObject();
        flags.addProperty(flag, value);
        predicate.add("flags", flags);
        return this;
    }

    protected JsonObject attunementObject() {
        if (!(attunementPredicate instanceof JsonObject)) {
            attunementPredicate = new JsonObject();
        }

        if (attunable == null) {
            attunable = true;
        }

        return (JsonObject) attunementPredicate;
    }

    public DataModelBuilder attunable(boolean attunable) {
        this.attunable = attunable;
        return this;
    }

    @HideFromJS
    @Nullable
    public String triviaText() {
        if (triviaKey != null) {
            return null;
        }

        return trivia != null ? trivia : "Simulated by a KubeJS data model.";
    }

    @HideFromJS
    @Nullable
    public String nameText() {
        return name;
    }

    @HideFromJS
    public String generatedNameKey() {
        return id.getNamespace() + ".hostilenetworks.model." + id.getPath().replace('/', '.');
    }

    @HideFromJS
    public String generatedTriviaKey() {
        return id.getNamespace() + ".hostilenetworks.trivia." + id.getPath().replace('/', '.');
    }

    protected abstract void writeTarget(JsonObject json);

    protected void writeExtra(JsonObject json) {
    }

    @HideFromJS
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        writeTarget(json);

        if (name != null) {
            JsonObject component = new JsonObject();
            component.addProperty("translate", generatedNameKey());
            component.addProperty("fallback", name);
            json.add("name", component);
        } else if (nameKey != null) {
            JsonObject component = new JsonObject();
            component.addProperty("translate", nameKey);
            json.add("name", component);
        }

        json.addProperty("name_color", nameColor);

        JsonObject display = new JsonObject();

        if (displayNbt != null) {
            display.addProperty("nbt", displayNbt);
        }

        if (displayScale != null) {
            display.addProperty("scale", displayScale);
        }

        if (displayX != null) {
            display.addProperty("x_offset", displayX);
            display.addProperty("y_offset", displayY);
            display.addProperty("z_offset", displayZ);
        }

        json.add("display", display);
        json.addProperty("sim_cost", simCost);
        json.add("input", HnnJson.ingredient(input));
        json.add("base_drop", baseDrop.deepCopy());
        json.addProperty("trivia", triviaKey != null ? triviaKey : generatedTriviaKey());

        JsonArray drops = new JsonArray();
        fabDrops.forEach(drop -> drops.add(drop.deepCopy()));
        json.add("fabricator_drops", drops);

        if (!requiredData.isEmpty()) {
            JsonObject map = new JsonObject();
            requiredData.forEach(map::addProperty);
            json.add("required_data", map);
        }

        if (!dataGained.isEmpty()) {
            JsonObject map = new JsonObject();
            dataGained.forEach(map::addProperty);
            json.add("data_gained", map);
        }

        if (attunable != null || attunementPredicate != null) {
            JsonObject attunement = new JsonObject();
            attunement.addProperty("attunable", attunable == null || attunable);
            attunement.add("predicate", attunementPredicate != null ? attunementPredicate.deepCopy() : new JsonObject());
            json.add("attunement", attunement);
        }

        writeExtra(json);
        return json;
    }
}
