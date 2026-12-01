package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.blakebr0.extendedcrafting.config.ModConfigs;
import com.blakebr0.extendedcrafting.tileentity.CraftingCoreTileEntity;
import com.mojang.serialization.DynamicOps;
import dev.latvian.mods.kubejs.KubeJSPaths;
import dev.latvian.mods.kubejs.component.DataComponentWrapper;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class KubeRecipeWriter {
    private static final char[] KEYS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+-_*/".toCharArray();
    private static final String INDENT = "  ";
    private static final Pattern WRAPPER = Pattern.compile("ServerEvents\\.recipes\\(\\s*\\(?\\s*([A-Za-z_$][\\w$]*)");
    private static final Object FILE_LOCK = new Object();

    private KubeRecipeWriter() {
    }

    enum Status {
        NONE, WRITTEN, DUPLICATE, NO_PERMISSION, NO_OUTPUT, INVALID, ERROR
    }

    static boolean canWrite(ServerPlayer player) {
        return player.hasPermissions(2) || player.server.isSingleplayerOwner(player.getGameProfile());
    }

    static Component noPermission() {
        return message("no_permission", "Only operators can write KubeJS scripts with the recipe maker.");
    }

    static void export(ServerPlayer player, ItemStack maker, ItemStack output, BlockEntity tile, KubeRecipeMaker.Machine machine) throws IOException {
        if (!canWrite(player)) {
            player.sendSystemMessage(noPermission());
            return;
        }

        if (output.isEmpty() || KubeRecipeMaker.isKubeMaker(output)) {
            player.sendSystemMessage(message("no_output", "Hold the recipe output in your other hand (the off hand) and use the KubeJS Recipe Maker again."));
            return;
        }

        DynamicOps<Tag> ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        boolean shapeless = KubeRecipeMaker.isShapeless(maker);
        Recipe recipe;

        if (machine == KubeRecipeMaker.Machine.COMBINATION) {
            CraftingCoreTileEntity core = (CraftingCoreTileEntity) tile;
            recipe = combination(core.getInventory().getStackInSlot(0), new ArrayList<>(core.getPedestalsWithItems().values()), "", ops);
        } else {
            IItemHandler inventory = ((BaseInventoryTileEntity) tile).getInventory();
            int slots = gridSlots(inventory);
            String suffix = switch (machine) {
                case TABLE -> ".tier(" + tier(slots) + ")";
                case FLUX_CRAFTER -> ".powerRate(" + ModConfigs.FLUX_CRAFTER_POWER_RATE.get() + ")";
                default -> "";
            };
            recipe = table(inventory::getStackInSlot, (int) Math.sqrt(slots), shapeless, false, suffix, ops);
        }

        if (recipe.error != null) {
            player.sendSystemMessage(recipe.error);
            return;
        }

        String type = machine == KubeRecipeMaker.Machine.COMBINATION ? machine.shaped : shapeless ? machine.shapeless : machine.shaped;
        String call = "recipes.extendedcrafting." + type + "(" + quote(itemString(output, ops)) + ", " + recipe.arguments + ")" + recipe.suffix;
        write(player, new RecipeMachine.Built(call, "extendedcrafting/" + type, BuiltInRegistries.ITEM.getKey(output.getItem())));
    }

    record Result(Status status, String file, Component detail) {
    }

    static Result exportMachine(ServerPlayer player, RecipeMachine machine, IntFunction<ItemStack> grid, ItemStack core, ItemStack catalyst,
                                ItemStack[] outputs, List<String> values) {
        try {
            if (!canWrite(player)) {
                player.sendSystemMessage(noPermission());
                return new Result(Status.NO_PERMISSION, "", Component.empty());
            }

            DynamicOps<Tag> ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            RecipeMachine.Built built;

            try {
                built = machine.builder().apply(new RecipeContext(machine, ops, grid, core, catalyst, outputs, values));
            } catch (RecipeContext.RecipeError error) {
                player.sendSystemMessage(error.component);
                return new Result(Status.INVALID, "", error.component);
            }

            return write(player, built);
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("KubeJS recipe maker failed", ex);
            Component error = message("error", "Could not write the KubeJS recipe: %s", String.valueOf(ex.getMessage()));
            player.sendSystemMessage(error);
            return new Result(Status.ERROR, "", error);
        }
    }

    private static Result write(ServerPlayer player, RecipeMachine.Built built) throws IOException {
        ResourceLocation outputId = built.outputId();
        String fileName = "generated_" + outputId.getNamespace() + ".js";
        Path file = KubeJSPaths.SERVER_SCRIPTS.resolve(fileName);
        String id;

        synchronized (FILE_LOCK) {
            String content = Files.exists(file) ? Files.readString(file, StandardCharsets.UTF_8) : "";
            String variable = wrapperVariable(content);
            String body = variable + "." + built.call();

            if (content.contains(body)) {
                player.sendSystemMessage(message("duplicate", "That recipe is already in %s", fileComponent(file)));
                return new Result(Status.DUPLICATE, fileName, Component.empty());
            }

            id = uniqueId(content, "kubejs:" + built.idPath() + "/" + outputId.getPath());
            String line = INDENT + body + ".id(" + quote(id) + ")\n";
            Files.createDirectories(file.getParent());
            Files.writeString(file, insert(content, line), StandardCharsets.UTF_8);
        }

        player.sendSystemMessage(message("written", "KubeJS recipe %s added to %s. Run /reload to load it.",
            Component.literal(id).withStyle(ChatFormatting.YELLOW), fileComponent(file)));
        return new Result(Status.WRITTEN, fileName, Component.empty());
    }

    record Recipe(String arguments, String suffix, Component error) {
        static Recipe error(Component error) {
            return new Recipe(null, null, error);
        }
    }

    static Recipe table(IntFunction<ItemStack> grid, int size, boolean shapeless, boolean trim, String suffix, DynamicOps<Tag> ops) {
        int slots = size * size;

        if (shapeless) {
            List<String> ingredients = new ArrayList<>();

            for (int i = 0; i < slots; i++) {
                ItemStack stack = grid.apply(i);

                if (!stack.isEmpty()) {
                    ingredients.add(quote(ingredientString(stack, true, ops)));
                }
            }

            if (ingredients.isEmpty()) {
                return Recipe.error(emptyGrid());
            }

            return new Recipe(list(ingredients), suffix, null);
        }

        int minRow = 0, maxRow = size - 1, minCol = 0, maxCol = size - 1;

        if (trim) {
            minRow = size;
            maxRow = -1;
            minCol = size;
            maxCol = -1;

            for (int i = 0; i < slots; i++) {
                if (!grid.apply(i).isEmpty()) {
                    minRow = Math.min(minRow, i / size);
                    maxRow = Math.max(maxRow, i / size);
                    minCol = Math.min(minCol, i % size);
                    maxCol = Math.max(maxCol, i % size);
                }
            }

            if (maxRow < 0) {
                return Recipe.error(emptyGrid());
            }
        }

        Map<String, Character> keys = new LinkedHashMap<>();
        List<String> pattern = new ArrayList<>();

        for (int row = minRow; row <= maxRow; row++) {
            StringBuilder line = new StringBuilder();

            for (int col = minCol; col <= maxCol; col++) {
                ItemStack stack = grid.apply(row * size + col);

                if (stack.isEmpty()) {
                    line.append(' ');
                    continue;
                }

                String ingredient = ingredientString(stack, true, ops);
                Character key = keys.get(ingredient);

                if (key == null) {
                    if (keys.size() >= KEYS.length) {
                        return Recipe.error(Component.translatable("message.extendedcrafting.max_unique_items_exceeded", KEYS.length));
                    }

                    key = KEYS[keys.size()];
                    keys.put(ingredient, key);
                }

                line.append(key);
            }

            pattern.add(quote(line.toString()));
        }

        if (keys.isEmpty()) {
            return Recipe.error(emptyGrid());
        }

        StringBuilder key = new StringBuilder("{\n");
        int index = 0;

        for (Map.Entry<String, Character> entry : keys.entrySet()) {
            char c = entry.getValue();
            String name = Character.isLetter(c) ? String.valueOf(c) : quote(String.valueOf(c));
            key.append(INDENT).append(INDENT).append(name).append(": ").append(quote(entry.getKey()));
            key.append(++index < keys.size() ? ",\n" : "\n");
        }

        key.append(INDENT).append('}');
        return new Recipe(list(pattern) + ", " + key, suffix, null);
    }

    static Recipe compressor(ItemStack input, int count, String suffix, DynamicOps<Tag> ops) {
        if (input.isEmpty()) {
            return Recipe.error(message("empty_input", "Put the item to compress in the Input slot."));
        }

        String ingredient = ingredientString(input, true, ops);
        return new Recipe(quote(count > 1 ? count + "x " + ingredient : ingredient), suffix, null);
    }

    static Recipe combination(ItemStack input, List<ItemStack> pedestals, String suffix, DynamicOps<Tag> ops) {
        if (input.isEmpty()) {
            return Recipe.error(message("empty_core", "Put the center item on the Crafting Core first."));
        }

        List<String> ingredients = new ArrayList<>();

        for (ItemStack stack : pedestals) {
            if (!stack.isEmpty()) {
                ingredients.add(quote(ingredientString(stack, true, ops)));
            }
        }

        if (ingredients.isEmpty()) {
            return Recipe.error(message("empty_pedestals", "Put the ingredients on the pedestals around the Crafting Core first."));
        }

        return new Recipe(quote(ingredientString(input, false, ops)) + ", " + list(ingredients), suffix, null);
    }

    static String ingredientString(ItemStack stack, boolean allowTag, DynamicOps<Tag> ops) {
        if (allowTag && ModConfigs.RECIPE_MAKER_USE_TAGS.get()) {
            TagKey<Item> tag = stack.getTags().findFirst().orElse(null);

            if (tag != null) {
                return "#" + tag.location();
            }
        }

        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();

        if (ModConfigs.RECIPE_MAKER_USE_DATA_COMPONENTS.get()) {
            DataComponentMap added = stack.getComponentsPatch().split().added().filter(Predicate.not(DataComponentType::isTransient));

            if (!added.isEmpty()) {
                DataComponentPatch.Builder builder = DataComponentPatch.builder();

                for (TypedDataComponent<?> component : added) {
                    put(builder, component);
                }

                return DataComponentWrapper.patchToString(new StringBuilder(id), ops, builder.build()).toString();
            }
        }

        return id;
    }

    static String itemString(ItemStack stack, DynamicOps<Tag> ops) {
        StringBuilder out = new StringBuilder();

        if (stack.getCount() > 1) {
            out.append(stack.getCount()).append("x ");
        }

        out.append(BuiltInRegistries.ITEM.getKey(stack.getItem()));

        if (!stack.isComponentsPatchEmpty()) {
            DataComponentWrapper.patchToString(out, ops, stack.getComponentsPatch());
        }

        return out.toString();
    }

    private static <T> void put(DataComponentPatch.Builder builder, TypedDataComponent<T> component) {
        builder.set(component.type(), component.value());
    }

    private static String list(List<String> values) {
        StringBuilder out = new StringBuilder("[\n");

        for (int i = 0; i < values.size(); i++) {
            out.append(INDENT).append(INDENT).append(values.get(i)).append(i + 1 < values.size() ? ",\n" : "\n");
        }

        return out.append(INDENT).append(']').toString();
    }

    static String quote(String value) {
        return "'" + value.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n") + "'";
    }

    private static int gridSlots(IItemHandler inventory) {
        int slots = inventory.getSlots();
        return slots >= 81 ? 81 : slots >= 49 ? 49 : slots >= 25 ? 25 : 9;
    }

    private static int tier(int slots) {
        return switch (slots) {
            case 81 -> 4;
            case 49 -> 3;
            case 25 -> 2;
            default -> 1;
        };
    }

    private static String wrapperVariable(String content) {
        Matcher matcher = WRAPPER.matcher(content);
        String variable = "event";

        while (matcher.find()) {
            variable = matcher.group(1);
        }

        return variable;
    }

    private static String uniqueId(String content, String base) {
        String id = base;

        for (int i = 2; content.contains("'" + id + "'"); i++) {
            id = base + "_" + i;
        }

        return id;
    }

    private static String insert(String content, String line) {
        if (content.isBlank()) {
            return "// Generated by the KubeJS Infinity Extras recipe maker (Extended Crafting Recipe Maker, type KubeJS).\n"
                + "// New recipes are added at the end of the block below; edit freely, then run /reload.\n\n"
                + "ServerEvents.recipes(event => {\n" + line + "})\n";
        }

        int wrapper = content.lastIndexOf("ServerEvents.recipes(");
        int close = content.lastIndexOf("})");

        if (wrapper >= 0 && close > wrapper) {
            int lineStart = content.lastIndexOf('\n', close - 1) + 1;
            String before = content.substring(0, lineStart);

            if (!content.substring(lineStart, close).isBlank()) {
                before = content.substring(0, close) + "\n";
                lineStart = close;
            }

            return before + line + content.substring(lineStart);
        }

        return content + (content.endsWith("\n") ? "\n" : "\n\n") + "ServerEvents.recipes(event => {\n" + line + "})\n";
    }

    static MutableComponent message(String key, String fallback, Object... args) {
        return Component.literal("[KubeJS] ").withStyle(ChatFormatting.GOLD)
            .append(Component.translatableWithFallback("message.kjsinfinityextras.extendedcrafting.recipe_maker." + key, fallback, args).withStyle(ChatFormatting.WHITE));
    }

    private static Component emptyGrid() {
        return message("empty_grid", "The crafting grid is empty.");
    }

    private static Component fileComponent(Path file) {
        Path root = KubeJSPaths.DIRECTORY.getParent();
        String shown = (root != null ? root.relativize(file) : file).toString().replace('\\', '/');
        String absolute = file.toAbsolutePath().normalize().toString();

        return Component.literal(shown).withStyle(style -> style
            .withColor(ChatFormatting.GREEN)
            .withUnderlined(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, absolute))
            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(absolute + "\n").append(
                Component.translatableWithFallback("message.kjsinfinityextras.extendedcrafting.recipe_maker.copy_path", "Click to copy the path"))))
        );
    }
}
