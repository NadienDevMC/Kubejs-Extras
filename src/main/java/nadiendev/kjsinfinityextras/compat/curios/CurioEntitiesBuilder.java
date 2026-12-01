package nadiendev.kjsinfinityextras.compat.curios;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashSet;
import java.util.Set;

public class CurioEntitiesBuilder {
    public final ResourceLocation id;
    private final Set<String> entities = new LinkedHashSet<>();
    private final Set<String> slots = new LinkedHashSet<>();
    private boolean replace;

    public CurioEntitiesBuilder(ResourceLocation id) {
        this.id = id;
    }

    public CurioEntitiesBuilder entities(String... ids) {
        if (ids != null) {
            for (String entity : ids) {
                if (entity == null || ResourceLocation.tryParse(entity.startsWith("#") ? entity.substring(1) : entity) == null) {
                    ConsoleJS.STARTUP.error("CuriosEvents.registry('entities'): invalid entity id '" + entity + "' in '" + id + "'");
                } else {
                    entities.add(entity);
                }
            }
        }

        return this;
    }

    public CurioEntitiesBuilder player() {
        return entities("minecraft:player");
    }

    public CurioEntitiesBuilder slots(String... ids) {
        if (ids != null) {
            for (String slot : ids) {
                if (slot == null || slot.isBlank()) {
                    ConsoleJS.STARTUP.error("CuriosEvents.registry('entities'): empty slot id in '" + id + "'");
                } else {
                    slots.add(CurioSlotBuilder.slotIdentifier(slot));
                }
            }
        }

        return this;
    }

    public CurioEntitiesBuilder replace() {
        this.replace = true;
        return this;
    }

    public CurioEntitiesBuilder replace(boolean replace) {
        this.replace = replace;
        return this;
    }

    @HideFromJS
    public boolean isEmpty() {
        return entities.isEmpty() || (slots.isEmpty() && !replace);
    }

    @HideFromJS
    public JsonObject toJson() {
        JsonObject json = new JsonObject();

        if (replace) {
            json.addProperty("replace", true);
        }

        JsonArray entityArray = new JsonArray();
        entities.forEach(entityArray::add);
        json.add("entities", entityArray);

        JsonArray slotArray = new JsonArray();
        slots.forEach(slotArray::add);
        json.add("slots", slotArray);
        return json;
    }
}
