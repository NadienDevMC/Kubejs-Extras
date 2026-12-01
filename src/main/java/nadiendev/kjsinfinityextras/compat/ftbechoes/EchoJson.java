package nadiendev.kjsinfinityextras.compat.ftbechoes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.util.RegistryAccessContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.item.ItemStack;

import java.util.List;

final class EchoJson {
    private EchoJson() {
    }

    static DynamicOps<JsonElement> ops() {
        return RegistryAccessContainer.current.json();
    }

    static JsonElement component(Component component) {
        return ComponentSerialization.CODEC.encodeStart(ops(), component)
            .resultOrPartial(error -> ConsoleJS.SERVER.error("FTB Echoes: failed to encode text '" + component.getString() + "': " + error))
            .orElse(JsonNull.INSTANCE);
    }

    static JsonElement components(List<Component> components) {
        if (components.size() == 1) {
            return component(components.getFirst());
        }

        JsonArray array = new JsonArray();
        components.forEach(c -> array.add(component(c)));
        return array;
    }

    static JsonElement item(ItemStack stack) {
        return ItemStack.CODEC.encodeStart(ops(), stack)
            .resultOrPartial(error -> ConsoleJS.SERVER.error("FTB Echoes: failed to encode item " + stack + ": " + error))
            .orElse(JsonNull.INSTANCE);
    }

    static JsonElement items(List<ItemStack> stacks) {
        if (stacks.size() == 1) {
            return item(stacks.getFirst());
        }

        JsonArray array = new JsonArray();
        stacks.forEach(s -> array.add(item(s)));
        return array;
    }

    static JsonObject command(String command, int permission, boolean silent, List<Component> description) {
        JsonObject json = new JsonObject();
        json.addProperty("run", command);
        json.addProperty("permission", permission);
        json.addProperty("silent", silent);

        if (!description.isEmpty()) {
            json.add("description", components(description));
        }

        return json;
    }
}
