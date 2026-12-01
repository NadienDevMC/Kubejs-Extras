package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BlockDataModelBuilder extends DataModelBuilder {
    private JsonElement block;
    private final List<JsonElement> variants = new ArrayList<>();
    private final List<JsonElement> upgradeConditions = new ArrayList<>();
    private boolean followConfig = true;

    public BlockDataModelBuilder(ResourceLocation id) {
        super(id);
        displayScale(3F);
    }

    private static JsonElement displayable(String block, @Nullable String displayItem) {
        String blockId = ResourceLocation.parse(block).toString();

        if (displayItem == null) {
            return new JsonPrimitive(blockId);
        }

        JsonObject json = new JsonObject();
        json.addProperty("block", blockId);
        json.add("display_stack", HnnJson.stack(displayItem));
        return json;
    }

    public BlockDataModelBuilder block(String block) {
        this.block = displayable(block, null);
        return this;
    }

    public BlockDataModelBuilder block(String block, String displayItem) {
        this.block = displayable(block, displayItem);
        return this;
    }

    public BlockDataModelBuilder variant(String block) {
        variants.add(displayable(block, null));
        return this;
    }

    public BlockDataModelBuilder variant(String block, String displayItem) {
        variants.add(displayable(block, displayItem));
        return this;
    }

    public BlockDataModelBuilder variants(String... blocks) {
        for (String block : blocks) {
            variant(block);
        }

        return this;
    }

    public BlockDataModelBuilder upgradeCondition(Object condition) {
        if (condition instanceof CharSequence type) {
            JsonObject json = new JsonObject();
            json.addProperty("condition", type.toString());
            upgradeConditions.add(json);
            return this;
        }

        upgradeConditions.add(HnnJson.toJson(condition));
        return this;
    }

    public BlockDataModelBuilder upgradeConditionField(String key, Object value) {
        if (upgradeConditions.isEmpty() || !(upgradeConditions.getLast() instanceof JsonObject last)) {
            ConsoleJS.STARTUP.error("Block data model '" + id + "': upgradeConditionField('" + key + "', ...) needs .upgradeCondition(type) before it");
            return this;
        }

        last.add(key, HnnJson.toJson(value));
        return this;
    }

    public BlockDataModelBuilder attunementBlocks(String... blocks) {
        if (blocks.length == 1) {
            attunementObject().addProperty("blocks", blocks[0]);
        } else {
            JsonArray array = new JsonArray();

            for (String block : blocks) {
                array.add(block);
            }

            attunementObject().add("blocks", array);
        }

        return this;
    }

    public BlockDataModelBuilder requiresNoSilkTouch() {
        JsonObject json = new JsonObject();
        json.addProperty("condition", "minecraft:reference");
        json.addProperty("name", "hostilenetworks:not_silk_touch");
        upgradeConditions.add(json);
        return this;
    }

    public BlockDataModelBuilder ignoreConfig() {
        this.followConfig = false;
        return this;
    }

    @Override
    protected void writeTarget(JsonObject json) {
        if (block == null) {
            throw new IllegalStateException("Block data model '" + id + "' has no .block(id)");
        }

        if (followConfig) {
            JsonArray conditions = new JsonArray();
            JsonObject condition = new JsonObject();
            condition.addProperty("type", "hostilenetworks:block_data_models_enabled");
            conditions.add(condition);
            json.add("neoforge:conditions", conditions);
        }

        json.addProperty("type", "hostilenetworks:block_data_model");
        json.add("block", block.deepCopy());
        JsonArray array = new JsonArray();
        variants.forEach(v -> array.add(v.deepCopy()));
        json.add("variants", array);
    }

    @Override
    protected void writeExtra(JsonObject json) {
        if (!upgradeConditions.isEmpty()) {
            JsonArray array = new JsonArray();
            upgradeConditions.forEach(c -> array.add(c.deepCopy()));
            json.add("upgrade_conditions", array);
        }
    }
}
