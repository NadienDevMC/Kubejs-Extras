package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import com.mojang.serialization.DynamicOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

final class RecipeContext {
    private static final String RM = "gui.kjsinfinityextras.recipe_maker.";

    final RecipeMachine machine;
    final DynamicOps<Tag> ops;
    final ItemStack core;
    final ItemStack catalyst;
    private final IntFunction<ItemStack> grid;
    private final ItemStack[] outputs;
    private final String[] values;

    RecipeContext(RecipeMachine machine, DynamicOps<Tag> ops, IntFunction<ItemStack> grid, ItemStack core, ItemStack catalyst,
                  ItemStack[] outputs, List<String> values) {
        this.machine = machine;
        this.ops = ops;
        this.grid = grid;
        this.core = core;
        this.catalyst = catalyst;
        this.outputs = outputs;
        this.values = new String[machine.fields().size()];

        for (int i = 0; i < this.values.length; i++) {
            String value = i < values.size() ? values.get(i) : "";
            this.values[i] = value == null ? "" : value.trim();
        }
    }

    ItemStack in(int i) {
        return i >= 0 && i < machine.inputs().size() ? grid.apply(machine.inputs().get(i).cell()) : ItemStack.EMPTY;
    }

    ItemStack requireIn(int i) {
        ItemStack stack = in(i);

        if (stack.isEmpty()) {
            throw error("missing_input", "Put an item in the %s slot.", slotName(i));
        }

        return stack;
    }

    ItemStack square(int i) {
        int size = machine.square();
        int offset = (9 - size) / 2;
        return grid.apply((i / size + offset) * 9 + i % size + offset);
    }

    ItemStack out(int i) {
        return i >= 0 && i < outputs.length && i < machine.outputs() ? outputs[i] : ItemStack.EMPTY;
    }

    ItemStack requireOut(int i) {
        ItemStack stack = out(i);

        if (stack.isEmpty()) {
            throw i == 0 ? error("no_output_gui", "Put the recipe output in the Output slot.")
                : error("missing_output", "Put an item in output slot %s.", i + 1);
        }

        return stack;
    }

    Component slotName(int i) {
        String label = i >= 0 && i < machine.inputs().size() ? machine.inputs().get(i).label() : null;
        return label != null ? Component.translatable(RM + "slot." + label) : Component.literal("#" + (i + 1));
    }

    List<String> inputs(boolean sized) {
        List<String> out = new ArrayList<>();

        for (int i = 0; i < machine.inputs().size(); i++) {
            ItemStack stack = in(i);

            if (!stack.isEmpty()) {
                out.add(sized ? sized(stack) : ing(stack));
            }
        }

        return out;
    }

    List<String> outputs() {
        List<String> out = new ArrayList<>();

        for (int i = 0; i < machine.outputs(); i++) {
            if (!out(i).isEmpty()) {
                out.add(item(out(i)));
            }
        }

        return out;
    }

    ItemStack firstOutput() {
        for (int i = 0; i < machine.outputs(); i++) {
            if (!out(i).isEmpty()) {
                return out(i);
            }
        }

        return ItemStack.EMPTY;
    }

    private int index(String field) {
        int index = machine.fieldIndex(field);

        if (index < 0) {
            throw new IllegalStateException("Unknown field " + field + " of " + machine.id());
        }

        return index;
    }

    Component fieldName(String field) {
        return Component.translatable(RM + "field." + field);
    }

    String raw(String field) {
        return values[index(field)];
    }

    int choice(String field) {
        RecipeMachine.Field definition = machine.fields().get(index(field));

        try {
            int value = Integer.parseInt(raw(field));
            return value >= 0 && value < definition.options().size() ? value : 0;
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    String number(String field) {
        String value = raw(field);

        if (value.isEmpty()) {
            return null;
        }

        boolean integer = machine.fields().get(index(field)).kind() == RecipeMachine.Kind.INT;

        try {
            if (integer) {
                return Long.toString(Long.parseLong(value));
            }

            BigDecimal decimal = new BigDecimal(value).stripTrailingZeros();
            return decimal.scale() <= 0 ? decimal.toBigInteger().toString() : decimal.toPlainString();
        } catch (NumberFormatException | ArithmeticException ex) {
            throw error("bad_number", "%s is not a valid number: %s", fieldName(field), value);
        }
    }

    String text(String field) {
        String value = raw(field);
        return value.isEmpty() ? null : value;
    }

    String requireText(String field) {
        String value = text(field);

        if (value == null) {
            throw error("missing_field", "Fill in the %s field.", fieldName(field));
        }

        return value;
    }

    String chains() {
        StringBuilder out = new StringBuilder();

        for (RecipeMachine.Field field : machine.fields()) {
            if (field.method() == null || field.kind() == RecipeMachine.Kind.CHOICE) {
                continue;
            }

            String value = field.kind() == RecipeMachine.Kind.TEXT ? text(field.name()) : number(field.name());

            if (value != null) {
                out.append('.').append(field.method()).append('(')
                    .append(field.kind() == RecipeMachine.Kind.TEXT ? quote(value) : value)
                    .append(')');
            }
        }

        return out.toString();
    }

    record Amount(String id, long amount) {
    }

    List<Amount> amounts(String field, boolean allowTags, boolean required) {
        String value = required ? requireText(field) : text(field);
        List<Amount> out = new ArrayList<>();

        if (value == null) {
            return out;
        }

        for (String part : value.split(",")) {
            String[] words = part.trim().split("\\s+");

            if (words.length == 0 || words[0].isEmpty()) {
                continue;
            }

            String id = words[0];
            String amount = words.length > 1 ? words[1] : null;

            if (words.length > 1 && id.matches("\\d+x")) {
                amount = id.substring(0, id.length() - 1);
                id = words[1];
            }

            if (words.length > 2) {
                throw badFluid(field, part);
            }

            id(field, id, allowTags);
            long count;

            try {
                count = amount == null ? 1000L : Long.parseLong(amount.endsWith("mB") ? amount.substring(0, amount.length() - 2) : amount);
            } catch (NumberFormatException ex) {
                throw badFluid(field, part);
            }

            if (count <= 0 || count > Integer.MAX_VALUE) {
                throw badFluid(field, part);
            }

            out.add(new Amount(id, count));
        }

        if (required && out.isEmpty()) {
            throw error("missing_field", "Fill in the %s field.", fieldName(field));
        }

        return out;
    }

    private RecipeError badFluid(String field, String part) {
        return error("bad_fluid", "%s: write \"id amount\" (e.g. minecraft:water 1000), not \"%s\".", fieldName(field), part.trim());
    }

    List<String> fluids(String field, boolean required) {
        List<String> out = new ArrayList<>();

        for (Amount amount : amounts(field, false, required)) {
            out.add("Fluid.of(" + quote(amount.id()) + ", " + amount.amount() + ")");
        }

        return out;
    }

    String fluid(String field, boolean required) {
        List<String> fluids = fluids(field, required);

        if (fluids.size() > 1) {
            throw error("one_fluid", "%s takes a single fluid.", fieldName(field));
        }

        return fluids.isEmpty() ? null : fluids.getFirst();
    }

    String amountString(String field, boolean required) {
        List<Amount> amounts = amounts(field, true, required);

        if (amounts.size() > 1) {
            throw error("one_fluid", "%s takes a single fluid.", fieldName(field));
        }

        return amounts.isEmpty() ? null : quote(amounts.getFirst().amount() + "x " + amounts.getFirst().id());
    }

    ResourceLocation amountId(String field) {
        List<Amount> amounts = amounts(field, true, true);
        String id = amounts.getFirst().id();
        return ResourceLocation.parse(id.startsWith("#") ? id.substring(1) : id);
    }

    private ResourceLocation id(String field, String value, boolean allowTag) {
        String id = value;

        if (id.startsWith("#")) {
            if (!allowTag) {
                throw error("fluid_tag", "%s: tags are not supported here, use an id (%s).", fieldName(field), value);
            }

            id = id.substring(1);
        }

        ResourceLocation location = ResourceLocation.tryParse(id);

        if (location == null) {
            throw error("bad_id", "%s: \"%s\" is not a valid id.", fieldName(field), value);
        }

        return location;
    }

    String idText(String field, boolean allowTag, boolean required) {
        String value = required ? requireText(field) : text(field);

        if (value == null) {
            return null;
        }

        id(field, value, allowTag);
        return quote(value);
    }

    String ing(ItemStack stack) {
        return quote(KubeRecipeWriter.ingredientString(stack, true, ops));
    }

    String sized(ItemStack stack) {
        String ingredient = KubeRecipeWriter.ingredientString(stack, true, ops);
        return quote(stack.getCount() > 1 ? stack.getCount() + "x " + ingredient : ingredient);
    }

    String item(ItemStack stack) {
        return quote(KubeRecipeWriter.itemString(stack, ops));
    }

    String block(ItemStack stack, Component slot) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            throw error("not_block", "%s must be a block.", slot);
        }

        return quote(BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()).toString());
    }

    static ResourceLocation id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    static String quote(String value) {
        return KubeRecipeWriter.quote(value);
    }

    static String array(List<String> values) {
        return "[" + String.join(", ", values) + "]";
    }

    static String oneOrArray(List<String> values) {
        return values.size() == 1 ? values.getFirst() : array(values);
    }

    static String args(String... values) {
        return String.join(", ", values);
    }

    static RecipeMachine.Built built(String call, String idPath, ResourceLocation outputId) {
        return new RecipeMachine.Built(call, idPath, outputId);
    }

    static RecipeError error(String key, String fallback, Object... args) {
        return new RecipeError(KubeRecipeWriter.message(key, fallback, args));
    }

    static final class RecipeError extends RuntimeException {
        final Component component;

        RecipeError(Component component) {
            super(component.getString(), null, false, false);
            this.component = component;
        }
    }
}
