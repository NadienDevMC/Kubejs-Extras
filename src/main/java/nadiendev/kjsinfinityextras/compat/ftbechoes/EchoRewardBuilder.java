package nadiendev.kjsinfinityextras.compat.ftbechoes;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EchoRewardBuilder {
    private final List<ItemStack> items = new ArrayList<>();
    private int experience;
    private int currency;
    @Nullable
    private String command;
    private int permission;
    private boolean silent = true;
    private final List<Component> commandDescription = new ArrayList<>();
    private final List<Component> description = new ArrayList<>();
    private boolean autoclaim = true;

    public EchoRewardBuilder item(ItemStack stack) {
        if (stack.isEmpty()) {
            ConsoleJS.SERVER.warn("FTB Echoes: stage reward: ignoring an empty item");
        } else {
            items.add(stack.copy());
        }

        return this;
    }

    public EchoRewardBuilder experience(int experience) {
        this.experience = Math.max(0, experience);
        return this;
    }

    public EchoRewardBuilder currency(int currency) {
        this.currency = Math.max(0, currency);
        return this;
    }

    public EchoRewardBuilder command(String command) {
        return command(command, 0, true);
    }

    public EchoRewardBuilder command(String command, int permission) {
        return command(command, permission, true);
    }

    public EchoRewardBuilder command(String command, int permission, boolean silent) {
        this.command = command;
        this.permission = Math.clamp(permission, 0, 4);
        this.silent = silent;
        return this;
    }

    public EchoRewardBuilder commandDescription(Component line) {
        commandDescription.add(line);
        return this;
    }

    public EchoRewardBuilder description(Component line) {
        description.add(line);
        return this;
    }

    public EchoRewardBuilder manualClaim() {
        this.autoclaim = false;
        return this;
    }

    JsonObject toJson() {
        JsonObject json = new JsonObject();

        if (!items.isEmpty()) {
            json.add("item", EchoJson.items(items));
        }

        if (experience > 0) {
            json.addProperty("experience", experience);
        }

        if (currency > 0) {
            json.addProperty("currency", currency);
        }

        if (command != null) {
            json.add("command", EchoJson.command(command, permission, silent, commandDescription));
        }

        if (!description.isEmpty()) {
            json.add("description", EchoJson.components(description));
        }

        json.addProperty("autoclaim", autoclaim);
        return json;
    }
}
