package nadiendev.kjsinfinityextras.compat.jei;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.latvian.mods.kubejs.client.KubeJSClient;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import java.util.List;

public final class JeiClientCommands {
    private JeiClientCommands() {
    }

    public static void register(RegisterClientCommandsEvent event) {
        registerTo(event.getDispatcher());
    }

    private static void registerTo(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("kube_jei")
            .then(Commands.literal("reload")
                .executes(ctx -> reload(ctx, false))
                .then(Commands.literal("all").executes(ctx -> reload(ctx, true))))
            .then(Commands.literal("categories").executes(JeiClientCommands::categories)));
    }

    private static int reload(CommandContext<CommandSourceStack> ctx, boolean all) {
        CommandSourceStack source = ctx.getSource();
        Minecraft minecraft = Minecraft.getInstance();

        try {
            KubeJSClient.reloadClientScripts();
        } catch (Throwable ex) {
            KubeJSInfinityExtras.LOGGER.error("/kube_jei reload: client scripts failed to reload", ex);
            source.sendFailure(Component.literal("Client scripts failed to reload: " + ex.getMessage()));
        }

        if (all && minecraft.player != null && minecraft.getConnection() != null && minecraft.player.hasPermissions(2)) {
            minecraft.getConnection().sendCommand("reload");
            source.sendSystemMessage(Component.literal("Reloaded client scripts and asked the server to /reload; JEI restarts when the new recipes arrive").withStyle(ChatFormatting.GREEN));
            return 1;
        }

        if (all) {
            source.sendSystemMessage(Component.literal("No permission for the server /reload; only client scripts and JEI are reloaded").withStyle(ChatFormatting.YELLOW));
        }

        if (JeiPluginListHook.restartJei()) {
            source.sendSystemMessage(Component.literal("Reloaded client scripts and restarted JEI").withStyle(ChatFormatting.GREEN));
            return 1;
        }

        source.sendFailure(Component.literal("Client scripts reloaded, but JEI could not be restarted (see the log)"));
        return 0;
    }

    private static int categories(CommandContext<CommandSourceStack> ctx) {
        List<ResourceLocation> ids = JeiState.knownCategoryIds();

        if (ids.isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("JEI is not running"));
            return 0;
        }

        MutableComponent message = Component.literal(ids.size() + " JEI categories: ").withStyle(ChatFormatting.GOLD);

        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i).toString();

            if (i > 0) {
                message.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
            }

            message.append(Component.literal(id).withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW)
                .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, id))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to copy")))));
        }

        ctx.getSource().sendSystemMessage(message);
        return ids.size();
    }
}
