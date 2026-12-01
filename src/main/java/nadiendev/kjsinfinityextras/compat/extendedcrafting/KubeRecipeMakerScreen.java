package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class KubeRecipeMakerScreen extends AbstractContainerScreen<KubeRecipeMakerMenu> {
    private static final String KEY = "gui.kjsinfinityextras.recipe_maker.";
    private static final int LEFT_X = 4;
    private static final int LEFT_W = 100;
    private static final int MACHINE_Y = 32;
    private static final int MACHINES_PER_PAGE = 8;
    private static final int PAGE_Y = 146;
    private static final int CHOICE_Y = 162;
    private static final int SAVE_Y = KubeRecipeMakerMenu.HEIGHT - 24;
    private static final int FIELD_X = KubeRecipeMakerMenu.CORE_X;
    private static final int FIELD_Y = 62;
    private static final int FIELD_ROW = 24;
    private static final int FIELD_W = 61;
    private static final int TEXT_W = KubeRecipeMakerMenu.WIDTH - KubeRecipeMakerMenu.CORE_X - 6;

    private static final int FIELD_BOTTOM = KubeRecipeMakerMenu.INV_Y - 2;

    private static final int FIELD_CONTENT = 21;

    private static final int STATUS_X = KubeRecipeMakerMenu.INV_X + 9 * 18 + 6;
    private static final int STATUS_Y = KubeRecipeMakerMenu.INV_Y;
    private static final int STATUS_W = KubeRecipeMakerMenu.WIDTH - STATUS_X - 6;
    private static final Set<String> AMOUNT_FIELDS = Set.of("fluidsIn", "fluidsOut", "fluidIn", "fluidOut", "fuel", "chemicalIn", "chemicalOut");

    private final Map<String, String> values = new HashMap<>();
    private final Map<String, Integer> choices = new HashMap<>();
    private final List<EditBox> boxes = new ArrayList<>();
    private final List<int[]> labels = new ArrayList<>();

    private final List<GhostField> ghostFields = new ArrayList<>();
    private List<RecipeMachine.Category> categories = List.of();
    private int categoryIndex = -1;
    private int page = -1;
    private int pages = 1;

    KubeRecipeMakerScreen(KubeRecipeMakerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = KubeRecipeMakerMenu.WIDTH;
        imageHeight = KubeRecipeMakerMenu.HEIGHT;
        titleLabelX = FIELD_X;
        titleLabelY = 6;
        inventoryLabelX = KubeRecipeMakerMenu.INV_X + 1;
        inventoryLabelY = KubeRecipeMakerMenu.INV_Y - 10;
    }

    @Override
    protected void init() {
        super.init();
        boxes.clear();
        labels.clear();
        ghostFields.clear();
        categories = RecipeMachines.categories();
        RecipeMachine current = menu.machine;

        if (categoryIndex < 0 || categoryIndex >= categories.size()) {
            categoryIndex = 0;

            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).id().equals(current.category())) {
                    categoryIndex = i;
                }
            }
        }

        if (categories.isEmpty()) {
            return;
        }

        addRenderableWidget(Button.builder(Component.literal("<"), b -> cycleCategory(-1))
            .bounds(leftPos + LEFT_X, topPos + 16, 14, 13).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> cycleCategory(1))
            .bounds(leftPos + LEFT_X + LEFT_W - 14, topPos + 16, 14, 13).build());

        List<RecipeMachine> machines = RecipeMachines.machines(categories.get(categoryIndex).id());
        pages = Math.max(1, (machines.size() + MACHINES_PER_PAGE - 1) / MACHINES_PER_PAGE);

        if (page < 0) {
            page = Math.max(0, machines.indexOf(current)) / MACHINES_PER_PAGE;
        }

        page = Math.min(page, pages - 1);

        for (int i = 0; i < MACHINES_PER_PAGE; i++) {
            int index = page * MACHINES_PER_PAGE + i;

            if (index >= machines.size()) {
                break;
            }

            RecipeMachine machine = machines.get(index);
            Button button = addRenderableWidget(Button.builder(Component.translatable(KEY + machine.labelKey()), b -> select(machine))
                .bounds(leftPos + LEFT_X, topPos + MACHINE_Y + i * 14, LEFT_W, 13)
                .tooltip(Tooltip.create(machineTooltip(machine)))
                .build());
            button.active = machine != current;
        }

        if (pages > 1) {
            addRenderableWidget(Button.builder(Component.literal("<"), b -> turnPage(-1))
                .bounds(leftPos + LEFT_X, topPos + PAGE_Y, 14, 13).build());
            addRenderableWidget(Button.builder(Component.literal(">"), b -> turnPage(1))
                .bounds(leftPos + LEFT_X + LEFT_W - 14, topPos + PAGE_Y, 14, 13).build());
        }

        int choiceRow = 0;
        int row = 0;
        int col = 0;
        int rows = fieldRows(current);
        int rowHeight = rows <= 1 ? FIELD_ROW : Math.min(FIELD_ROW, (FIELD_BOTTOM - FIELD_CONTENT - FIELD_Y) / (rows - 1));

        for (RecipeMachine.Field field : current.fields()) {
            if (field.kind() == RecipeMachine.Kind.CHOICE) {
                int[] state = {choice(field)};
                Button button = Button.builder(choiceText(field, state[0]), b -> {
                        state[0] = (state[0] + 1) % field.options().size();
                        choices.put(field.name(), state[0]);
                        b.setMessage(choiceText(field, state[0]));
                    })
                    .bounds(leftPos + LEFT_X, topPos + CHOICE_Y + choiceRow * 15, LEFT_W, 14)
                    .build();

                if (field.method() != null) {
                    button.setTooltip(Tooltip.create(Component.literal("." + field.method())));
                } else if ("tier".equals(field.name())) {
                    button.setTooltip(Tooltip.create(Component.translatable(KEY + "tier.tooltip", (current.square() - 1) / 2)));
                } else if ("shape".equals(field.name())) {
                    button.setTooltip(Tooltip.create(Component.translatable(KEY + "shape.tooltip")));
                }

                addRenderableWidget(button);
                choiceRow++;
                continue;
            }

            boolean text = field.kind() == RecipeMachine.Kind.TEXT;

            if (text && col != 0) {
                row++;
                col = 0;
            }

            int x = FIELD_X + col * (FIELD_W + 4);
            int y = FIELD_Y + row * rowHeight;
            int width = text ? TEXT_W : FIELD_W;
            EditBox box = new EditBox(font, leftPos + x, topPos + y + 9, width, 12, Component.translatable(KEY + field.labelKey()));
            box.setMaxLength(text ? 256 : 24);

            if (field.kind() == RecipeMachine.Kind.INT) {
                box.setFilter(s -> s.chars().allMatch(c -> Character.isDigit(c) || c == '-'));
            } else if (field.kind() == RecipeMachine.Kind.NUMBER) {
                box.setFilter(s -> s.chars().allMatch(c -> Character.isDigit(c) || c == '-' || c == '.' || c == 'e' || c == 'E'));
            }

            box.setValue(values.getOrDefault(field.name(), ""));
            box.setResponder(value -> values.put(field.name(), value));
            box.setHint((AMOUNT_FIELDS.contains(field.name()) ? Component.translatable(KEY + "field.hint.amount")
                : Component.translatable(KEY + "field.default")).withStyle(ChatFormatting.DARK_GRAY));
            box.setTooltip(Tooltip.create(fieldTooltip(field)));
            boxes.add(addRenderableWidget(box));

            if (AMOUNT_FIELDS.contains(field.name()) || "fluid".equals(field.name())) {
                ghostFields.add(new GhostField(box, field.name()));
            }

            labels.add(new int[]{current.fields().indexOf(field), x, y, width});

            if (text) {
                row++;
            } else if (++col == 2) {
                col = 0;
                row++;
            }
        }

        addRenderableWidget(Button.builder(Component.translatable(KEY + "save"), b -> save())
            .bounds(leftPos + LEFT_X, topPos + SAVE_Y, LEFT_W, 18)
            .tooltip(Tooltip.create(Component.translatable(KEY + "save.tooltip")))
            .build());
    }

    private static int fieldRows(RecipeMachine machine) {
        int row = 0;
        int col = 0;

        for (RecipeMachine.Field field : machine.fields()) {
            if (field.kind() == RecipeMachine.Kind.CHOICE) {
                continue;
            }

            if (field.kind() == RecipeMachine.Kind.TEXT) {
                row += col != 0 ? 2 : 1;
                col = 0;
            } else if (++col == 2) {
                col = 0;
                row++;
            }
        }

        return row + (col != 0 ? 1 : 0);
    }

    record GhostField(EditBox box, String name) {
        boolean chemical() {
            return name.startsWith("chemical");
        }

        boolean list() {
            return "fluidsIn".equals(name) || "fluidsOut".equals(name);
        }

        void drop(String id, long amount) {
            String entry = "fluid".equals(name) ? id : id + " " + (amount <= 0 ? 1000 : amount);
            String current = box.getValue().trim();
            box.setValue(list() && !current.isEmpty() ? current + ", " + entry : entry);
        }
    }

    List<GhostField> ghostFields() {
        return ghostFields;
    }

    private int choice(RecipeMachine.Field field) {
        Integer value = choices.get(field.name());

        if (value == null) {
            value = "shape".equals(field.name()) && menu.initialShapeless ? 1 : 0;
            choices.put(field.name(), value);
        }

        return value;
    }

    private static Component choiceText(RecipeMachine.Field field, int option) {
        Component text = Component.translatable(KEY + field.options().get(option));
        return field.choiceKey() != null ? Component.translatable(KEY + field.choiceKey(), text) : text;
    }

    private static Component machineTooltip(RecipeMachine machine) {
        return machine.signature() != null ? Component.literal(machine.signature()) : Component.translatable(KEY + machine.labelKey() + ".tooltip");
    }

    private static Component fieldTooltip(RecipeMachine.Field field) {
        if (field.tooltipKey() != null) {
            return Component.translatable(KEY + field.tooltipKey());
        }

        if (field.method() != null) {
            return Component.literal("." + field.method() + "(value)\n").append(Component.translatable(KEY + "field.empty"));
        }

        return Component.translatable(KEY + field.labelKey() + ".tooltip");
    }

    private void cycleCategory(int delta) {
        if (categories.isEmpty()) {
            return;
        }

        categoryIndex = Math.floorMod(categoryIndex + delta, categories.size());
        page = 0;
        List<RecipeMachine> machines = RecipeMachines.machines(categories.get(categoryIndex).id());

        if (!machines.isEmpty()) {
            select(machines.getFirst());
        } else {
            rebuildWidgets();
        }
    }

    private void turnPage(int delta) {
        page = Math.floorMod(page + delta, pages);
        rebuildWidgets();
    }

    private void select(RecipeMachine machine) {
        if (minecraft == null || minecraft.player == null) {
            return;
        }

        if (machine != menu.machine) {
            menu.select(minecraft.player, machine);
            PacketDistributor.sendToServer(new KubeRecipeMakerMenu.SelectPayload(menu.containerId, machine.id()));
            values.clear();
            choices.clear();
        }

        rebuildWidgets();
    }

    private void save() {
        List<String> payload = new ArrayList<>();

        for (RecipeMachine.Field field : menu.machine.fields()) {
            payload.add(field.kind() == RecipeMachine.Kind.CHOICE ? Integer.toString(choice(field)) : values.getOrDefault(field.name(), ""));
        }

        PacketDistributor.sendToServer(new KubeRecipeMakerMenu.SavePayload(menu.containerId, menu.machine.id(), payload));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (EditBox box : boxes) {
            if (box.visible && box.isFocused() && keyCode != GLFW.GLFW_KEY_ESCAPE) {
                return box.keyPressed(keyCode, scanCode, modifiers) || box.canConsumeInput() || super.keyPressed(keyCode, scanCode, modifiers);
            }
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        panel(graphics, x, y, imageWidth, imageHeight);

        for (Slot slot : menu.slots) {
            if (slot.isActive()) {
                slot(graphics, x + slot.x - 1, y + slot.y - 1);
            }
        }

        if (menu.machine.outputs() >= 1) {
            graphics.renderOutline(x + KubeRecipeMakerMenu.OUTPUT_X - 4, y + KubeRecipeMakerMenu.OUTPUT_Y - 4, 26, 26, 0xFF555555);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int color = 0x404040;
        RecipeMachine machine = menu.machine;
        graphics.drawString(font, title, titleLabelX, titleLabelY, color, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, color, false);

        if (!categories.isEmpty()) {
            drawFit(graphics, categoryName(categories.get(categoryIndex)), LEFT_X + LEFT_W / 2, 19, LEFT_W - 32, color, true);
        }

        if (pages > 1) {
            String text = (page + 1) + "/" + pages;
            graphics.drawString(font, text, LEFT_X + LEFT_W / 2 - font.width(text) / 2, PAGE_Y + 3, color, false);
        }

        int gridCenter = KubeRecipeMakerMenu.GRID_X + 81;
        Component header = machine.signature() != null ? Component.translatable(KEY + machine.labelKey())
            : Component.translatable(KEY + machine.labelKey() + ".tooltip");
        drawFit(graphics, header, gridCenter, 6, 160, color, true);

        if (machine.id().equals(RecipeMachines.EC + ".compressor")) {
            graphics.drawWordWrap(font, Component.translatable(KEY + "help.compressor"), KubeRecipeMakerMenu.GRID_X + 4,
                KubeRecipeMakerMenu.GRID_Y + 60, 154, color);
        }

        for (RecipeMachine.InputSlot input : machine.inputs()) {
            if (input.label() != null) {
                Component label = Component.translatable(KEY + "slot." + input.label());
                int sx = KubeRecipeMakerMenu.GRID_X + (input.cell() % 9) * 18 + 9;
                int sy = KubeRecipeMakerMenu.GRID_Y + (input.cell() / 9) * 18 - 9;
                drawFit(graphics, label, sx, sy, 52, color, true);
            }
        }

        int labelY = KubeRecipeMakerMenu.SLOT_Y - 12;

        if (machine.outputs() >= 1) {
            Component output = Component.translatable(KEY + "output");
            graphics.drawString(font, output, KubeRecipeMakerMenu.OUTPUT_X + 9 - font.width(output) / 2, KubeRecipeMakerMenu.OUTPUT_Y - 13, color, false);
        }

        if (machine.core()) {
            String key = machine.id().equals(RecipeMachines.EC + ".combination") ? "core" : "input";
            graphics.drawString(font, Component.translatable(KEY + key), KubeRecipeMakerMenu.CORE_X - 1, labelY, color, false);
        }

        if (machine.catalyst()) {
            graphics.drawString(font, Component.translatable(KEY + "catalyst"), KubeRecipeMakerMenu.CATALYST_X - 2,
                KubeRecipeMakerMenu.SLOT_Y + 22, color, false);
        }

        for (int[] label : labels) {
            RecipeMachine.Field field = machine.fields().get(label[0]);
            drawFit(graphics, Component.translatable(KEY + field.labelKey()), label[1], label[2], label[3], color, false);
        }

        Component status = statusText();

        if (status != null) {
            graphics.drawWordWrap(font, status, STATUS_X, STATUS_Y, STATUS_W, color);
        }
    }

    private Component categoryName(RecipeMachine.Category category) {
        if (category.labelKey() != null) {
            return Component.translatable(KEY + category.labelKey());
        }

        return ModList.get().getModContainerById(category.modId())
            .<Component>map(container -> Component.literal(container.getModInfo().getDisplayName()))
            .orElse(Component.literal(category.id()));
    }

    private void drawFit(GuiGraphics graphics, Component text, int x, int y, int maxWidth, int color, boolean centered) {
        int width = font.width(text);

        if (width <= maxWidth) {
            graphics.drawString(font, text, centered ? x - width / 2 : x, y, color, false);
            return;
        }

        float scale = (float) maxWidth / width;
        float left = centered ? x - maxWidth / 2f : x;
        float top = y + (font.lineHeight - font.lineHeight * scale) / 2f;
        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    private Component statusText() {
        return switch (menu.status) {
            case NONE -> null;
            case WRITTEN -> Component.translatable(KEY + "status.written", menu.lastFile).withStyle(ChatFormatting.DARK_GREEN);
            case DUPLICATE -> Component.translatable(KEY + "status.duplicate", menu.lastFile).withStyle(ChatFormatting.GOLD);
            case NO_PERMISSION -> Component.translatable(KEY + "status.no_permission").withStyle(ChatFormatting.DARK_RED);
            case NO_OUTPUT -> Component.translatable(KEY + "status.no_output").withStyle(ChatFormatting.DARK_RED);
            case INVALID -> menu.detail.getString().isEmpty() ? Component.translatable(KEY + "status.invalid").withStyle(ChatFormatting.DARK_RED)
                : Component.literal(menu.detail.getString().replaceFirst("^\\[KubeJS] ", "")).withStyle(ChatFormatting.DARK_RED);
            case ERROR -> Component.translatable(KEY + "status.error").withStyle(ChatFormatting.DARK_RED);
        };
    }

    private static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x + 1, y, x + width - 1, y + height, 0xFF000000);
        graphics.fill(x, y + 1, x + width, y + height - 1, 0xFF000000);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFFFFFFFF);
        graphics.fill(x + 2, y + 2, x + width - 1, y + height - 1, 0xFF555555);
        graphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, 0xFFC6C6C6);
    }

    private static void slot(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
    }
}
