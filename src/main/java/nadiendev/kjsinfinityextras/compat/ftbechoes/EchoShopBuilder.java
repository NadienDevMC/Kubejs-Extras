package nadiendev.kjsinfinityextras.compat.ftbechoes;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EchoShopBuilder {
    final String name;
    private final List<ItemStack> items = new ArrayList<>();
    private int cost = 1;
    private final List<Component> description = new ArrayList<>();
    @Nullable
    private String icon;
    @Nullable
    private JsonObject command;
    @Nullable
    private Integer maxClaims;
    private boolean perPlayerMax;
    @Nullable
    private Integer maxStage;

    public EchoShopBuilder(String name) {
        this.name = name;
    }

    public EchoShopBuilder item(ItemStack stack) {
        if (stack.isEmpty()) {
            ConsoleJS.SERVER.warn("FTB Echoes: shop entry '" + name + "': ignoring an empty item");
        } else {
            items.add(stack.copy());
        }

        return this;
    }

    public EchoShopBuilder cost(int cost) {
        this.cost = Math.max(1, cost);
        return this;
    }

    public EchoShopBuilder description(Component line) {
        description.add(line);
        return this;
    }

    public EchoShopBuilder icon(String icon) {
        this.icon = icon;
        return this;
    }

    public EchoShopBuilder command(String command) {
        return command(command, 0, true);
    }

    public EchoShopBuilder command(String command, int permission) {
        return command(command, permission, true);
    }

    public EchoShopBuilder command(String command, int permission, boolean silent) {
        this.command = EchoJson.command(command, Math.clamp(permission, 0, 4), silent, List.of());
        return this;
    }

    public EchoShopBuilder maxClaims(int maxClaims) {
        this.maxClaims = Math.max(1, maxClaims);
        return this;
    }

    public EchoShopBuilder perPlayerMaxClaims() {
        this.perPlayerMax = true;
        return this;
    }

    public EchoShopBuilder maxStage(int maxStage) {
        this.maxStage = maxStage;
        return this;
    }

    @Nullable
    JsonObject toJson() {
        if (items.isEmpty() && (command == null || icon == null)) {
            ConsoleJS.SERVER.error("FTB Echoes: shop entry '" + name + "' needs .item(...), or .command(...) and .icon(...)");
            return null;
        }

        if (!items.isEmpty() && command != null) {
            ConsoleJS.SERVER.error("FTB Echoes: shop entry '" + name + "' can not have both items and a command");
            return null;
        }

        JsonObject json = new JsonObject();
        json.addProperty("name", name);

        if (!items.isEmpty()) {
            json.add("item", EchoJson.items(items));
        }

        json.addProperty("cost", cost);

        if (!description.isEmpty()) {
            json.add("description", EchoJson.components(description));
        }

        if (icon != null) {
            json.addProperty("icon", icon);
        }

        if (command != null) {
            json.add("command", command);
        }

        if (maxClaims != null) {
            json.addProperty("max_claims", maxClaims);
        }

        if (perPlayerMax) {
            json.addProperty("per_player_max_claims", true);
        }

        if (maxStage != null) {
            json.addProperty("max_stage", maxStage);
        }

        return json;
    }
}
