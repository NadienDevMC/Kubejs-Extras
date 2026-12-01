package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public final class KubeRecipeMakerMenu extends AbstractContainerMenu {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, KubeJSInfinityExtras.MOD_ID);
    static final DeferredHolder<MenuType<?>, MenuType<KubeRecipeMakerMenu>> TYPE = MENUS.register("extendedcrafting_recipe_maker",
        () -> IMenuTypeExtension.create(KubeRecipeMakerMenu::new));

    static final int WIDTH = 436;
    static final int HEIGHT = 278;
    static final int GRID_X = 108;
    static final int GRID_Y = 18;

    static final int INV_X = (WIDTH - 9 * 18) / 2;
    static final int INV_Y = GRID_Y + 9 * 18 + 16;
    static final int SLOT_Y = 30;
    static final int CORE_X = 304;
    static final int CATALYST_X = 342;

    static final int OUTPUT_X = GRID_X + 9 * 18 + 8;
    static final int OUTPUT_Y = GRID_Y + 9 * 18 / 2 - 9;
    static final int EXTRA_OUTPUT_Y = OUTPUT_Y + 26;

    static final int GRID_SLOTS = 81;
    static final int OUTPUT_SLOT = 81;
    static final int CORE_SLOT = 82;
    static final int CATALYST_SLOT = 83;
    static final int EXTRA_OUTPUT_SLOT = 84;
    static final int PLAYER_START = EXTRA_OUTPUT_SLOT + RecipeMachine.MAX_OUTPUTS - 1;
    static final int PLAYER_END = PLAYER_START + 36;

    private final Container grid = new SimpleContainer(GRID_SLOTS);

    private final Container extras = new SimpleContainer(3 + RecipeMachine.MAX_OUTPUTS - 1);
    final boolean initialShapeless;
    RecipeMachine machine;

    KubeRecipeWriter.Status status = KubeRecipeWriter.Status.NONE;
    String lastFile = "";
    Component detail = Component.empty();

    private KubeRecipeMakerMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, RecipeMachines.byId(buf.readUtf()), buf.readBoolean());
    }

    private KubeRecipeMakerMenu(int id, Inventory inventory, RecipeMachine machine, boolean shapeless) {
        super(TYPE.get(), id);
        this.machine = machine;
        this.initialShapeless = shapeless;

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int index = row * 9 + col;
                addSlot(new MakerSlot(grid, index, GRID_X + col * 18 + 1, GRID_Y + row * 18 + 1, i -> this.machine.cellActive(i)));
            }
        }

        addSlot(new MakerSlot(extras, 0, OUTPUT_X + 1, OUTPUT_Y + 1, i -> this.machine.outputs() >= 1));
        addSlot(new MakerSlot(extras, 1, CORE_X + 1, SLOT_Y + 1, i -> this.machine.core()));
        addSlot(new MakerSlot(extras, 2, CATALYST_X + 1, SLOT_Y + 1, i -> this.machine.catalyst()));

        for (int k = 1; k < RecipeMachine.MAX_OUTPUTS; k++) {
            int output = k;
            addSlot(new MakerSlot(extras, 2 + k, OUTPUT_X + 1, EXTRA_OUTPUT_Y + (k - 1) * 18 + 1, i -> this.machine.outputs() > output));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * 18 + 1, INV_Y + row * 18 + 1));
            }
        }

        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INV_X + col * 18 + 1, INV_Y + 58 + 1));
        }
    }

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
        modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("2").optional()
            .playToServer(SelectPayload.TYPE, SelectPayload.STREAM_CODEC, KubeRecipeMakerMenu::handleSelect)
            .playToServer(SavePayload.TYPE, SavePayload.STREAM_CODEC, KubeRecipeMakerMenu::handleSave)
            .playToClient(StatusPayload.TYPE, StatusPayload.STREAM_CODEC, KubeRecipeMakerMenu::handleStatus));

        if (FMLEnvironment.dist.isClient()) {
            KubeRecipeMakerClient.register(modBus);
        }
    }

    static void open(ServerPlayer player, boolean shapeless) {
        if (!KubeRecipeWriter.canWrite(player)) {
            player.sendSystemMessage(KubeRecipeWriter.noPermission());
            return;
        }

        RecipeMachine machine = RecipeMachines.DEFAULT;
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new KubeRecipeMakerMenu(id, inventory, machine, shapeless),
            Component.translatable("gui.kjsinfinityextras.recipe_maker.title")), buf -> {
            buf.writeUtf(machine.id());
            buf.writeBoolean(shapeless);
        });
    }

    private static void handleSelect(SelectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof KubeRecipeMakerMenu menu
                && menu.containerId == payload.containerId()) {
                RecipeMachine machine = RecipeMachines.find(payload.machine());

                if (machine != null) {
                    menu.select(player, machine);
                }
            }
        });
    }

    private static void handleSave(SavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof KubeRecipeMakerMenu menu
                && menu.containerId == payload.containerId()) {
                RecipeMachine machine = RecipeMachines.find(payload.machine());

                if (machine != null) {
                    if (machine != menu.machine) {
                        menu.select(player, machine);
                    }

                    menu.save(player, payload.values());
                }
            }
        });
    }

    private static void handleStatus(StatusPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() != null && context.player().containerMenu instanceof KubeRecipeMakerMenu menu
                && menu.containerId == payload.containerId()) {
                KubeRecipeWriter.Status[] values = KubeRecipeWriter.Status.values();
                menu.status = payload.status() >= 0 && payload.status() < values.length ? values[payload.status()] : KubeRecipeWriter.Status.NONE;
                menu.lastFile = payload.file();
                menu.detail = payload.detail();
            }
        });
    }

    void select(Player player, RecipeMachine machine) {
        this.machine = machine;
        status = KubeRecipeWriter.Status.NONE;
        detail = Component.empty();

        if (!player.level().isClientSide()) {
            for (int i = 0; i < PLAYER_START; i++) {
                Slot slot = slots.get(i);

                if (!slot.isActive() && slot.hasItem()) {
                    giveBack(player, slot.remove(slot.getItem().getCount()));
                }
            }

            broadcastChanges();
        }
    }

    private void save(ServerPlayer player, List<String> values) {
        ItemStack[] outputs = new ItemStack[RecipeMachine.MAX_OUTPUTS];
        outputs[0] = extras.getItem(0);

        for (int k = 1; k < RecipeMachine.MAX_OUTPUTS; k++) {
            outputs[k] = extras.getItem(2 + k);
        }

        KubeRecipeWriter.Result result = KubeRecipeWriter.exportMachine(player, machine, grid::getItem, extras.getItem(1), extras.getItem(2),
            outputs, values);
        PacketDistributor.sendToPlayer(player, new StatusPayload(containerId, result.status().ordinal(), result.file(), result.detail()));
    }

    private static void giveBack(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        if (player.isAlive() && !(player instanceof ServerPlayer sp && sp.hasDisconnected())) {
            player.getInventory().placeItemBackInInventory(stack);
        } else {
            player.drop(stack, false);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);

        if (!player.level().isClientSide()) {
            clearContainer(player, grid);
            clearContainer(player, extras);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);

        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < PLAYER_START) {
            if (!moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, GRID_SLOTS, false) && !moveItemStackTo(stack, CORE_SLOT, CATALYST_SLOT + 1, false)) {
            int hotbar = PLAYER_END - 9;

            if (index < hotbar ? !moveItemStackTo(stack, hotbar, PLAYER_END, false) : !moveItemStackTo(stack, PLAYER_START, hotbar, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return copy.getCount() == stack.getCount() ? ItemStack.EMPTY : copy;
    }

    private interface Active {
        boolean test(int index);
    }

    private static final class MakerSlot extends Slot {
        private final Active active;

        MakerSlot(Container container, int index, int x, int y, Active active) {
            super(container, index, x, y);
            this.active = active;
        }

        @Override
        public boolean isActive() {
            return active.test(getContainerSlot());
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return isActive();
        }
    }

    record SelectPayload(int containerId, String machine) implements CustomPacketPayload {
        static final Type<SelectPayload> TYPE = new Type<>(KubeJSInfinityExtras.id("extendedcrafting_recipe_maker_select"));
        static final StreamCodec<RegistryFriendlyByteBuf, SelectPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SelectPayload::containerId,
            ByteBufCodecs.stringUtf8(256), SelectPayload::machine,
            SelectPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    record SavePayload(int containerId, String machine, List<String> values) implements CustomPacketPayload {
        static final Type<SavePayload> TYPE = new Type<>(KubeJSInfinityExtras.id("extendedcrafting_recipe_maker_save"));
        static final StreamCodec<RegistryFriendlyByteBuf, SavePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SavePayload::containerId,
            ByteBufCodecs.stringUtf8(256), SavePayload::machine,
            ByteBufCodecs.stringUtf8(1024).apply(ByteBufCodecs.list(RecipeMachine.MAX_FIELDS)), SavePayload::values,
            SavePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    record StatusPayload(int containerId, int status, String file, Component detail) implements CustomPacketPayload {
        static final Type<StatusPayload> TYPE = new Type<>(KubeJSInfinityExtras.id("extendedcrafting_recipe_maker_status"));
        static final StreamCodec<RegistryFriendlyByteBuf, StatusPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StatusPayload::containerId,
            ByteBufCodecs.VAR_INT, StatusPayload::status,
            ByteBufCodecs.stringUtf8(256), StatusPayload::file,
            ComponentSerialization.TRUSTED_STREAM_CODEC, StatusPayload::detail,
            StatusPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
