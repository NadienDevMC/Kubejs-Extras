package nadiendev.kjsinfinityextras.compat.agritechtwo;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AgritechDataMapKubeEvent implements KubeEvent {
    @HideFromJS
    public static final class Data {
        final Map<String, JsonObject> fertilizers = new LinkedHashMap<>();
        final List<String> removedFertilizers = new ArrayList<>();
        final Map<String, JsonObject> soils = new LinkedHashMap<>();
        final List<String> removedSoils = new ArrayList<>();
    }

    private final String target;
    private final Data data;

    public AgritechDataMapKubeEvent(String target, Data data) {
        this.target = target;
        this.data = data;
    }

    public AgritechDataMapKubeEvent add(String item, float growthModifier) {
        requireTarget(AgritechSupport.SOIL_MODIFIERS, "add(item, growthModifier)");
        JsonObject json = new JsonObject();
        json.addProperty("growth_modifier", growthModifier);
        data.soils.put(key(item), json);
        return this;
    }

    public AgritechDataMapKubeEvent add(String item, float speedMultiplier, float yieldMultiplier) {
        requireTarget(AgritechSupport.FERTILIZERS, "add(item, speedMultiplier, yieldMultiplier)");
        JsonObject json = new JsonObject();
        json.addProperty("speed_multiplier", speedMultiplier);
        json.addProperty("yield_multiplier", yieldMultiplier);
        data.fertilizers.put(key(item), json);
        return this;
    }

    public AgritechDataMapKubeEvent remove(String item) {
        String key = key(item);

        if (AgritechSupport.FERTILIZERS.equals(target)) {
            data.fertilizers.remove(key);
            data.removedFertilizers.add(key);
        } else {
            data.soils.remove(key);
            data.removedSoils.add(key);
        }

        return this;
    }

    private void requireTarget(String expected, String method) {
        if (!expected.equals(target)) {
            throw new IllegalArgumentException(method + " is only valid for registry('" + expected + "'), not '" + target + "'");
        }
    }

    private static String key(String item) {
        if (item.startsWith("#")) {
            return "#" + ResourceLocation.parse(item.substring(1));
        }

        return ResourceLocation.parse(item).toString();
    }
}
