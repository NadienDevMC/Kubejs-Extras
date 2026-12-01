package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import com.blakebr0.extendedcrafting.api.component.RecipeMakerComponent;
import com.blakebr0.extendedcrafting.config.ModFeatureFlags;
import com.blakebr0.extendedcrafting.init.ModCreativeModeTabs;
import com.blakebr0.extendedcrafting.init.ModDataComponentTypes;
import com.blakebr0.extendedcrafting.init.ModItems;
import com.blakebr0.extendedcrafting.tileentity.AdvancedTableTileEntity;
import com.blakebr0.extendedcrafting.tileentity.AutoTableTileEntity;
import com.blakebr0.extendedcrafting.tileentity.BasicTableTileEntity;
import com.blakebr0.extendedcrafting.tileentity.CraftingCoreTileEntity;
import com.blakebr0.extendedcrafting.tileentity.EliteTableTileEntity;
import com.blakebr0.extendedcrafting.tileentity.EnderCrafterTileEntity;
import com.blakebr0.extendedcrafting.tileentity.FluxCrafterTileEntity;
import com.blakebr0.extendedcrafting.tileentity.UltimateTableTileEntity;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class KubeRecipeMaker {
    public static final String TYPE = "KubeJS";

    private static boolean registered;

    private KubeRecipeMaker() {
    }

    static synchronized void register() {
        if (registered) {
            return;
        }

        registered = true;
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, PlayerInteractEvent.RightClickBlock.class, KubeRecipeMaker::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, PlayerInteractEvent.RightClickItem.class, KubeRecipeMaker::onRightClickItem);
        IEventBus modBus = ModList.get().getModContainerById(KubeJSInfinityExtras.MOD_ID).map(ModContainer::getEventBus).orElse(null);

        if (modBus != null) {
            modBus.addListener(BuildCreativeModeTabContentsEvent.class, KubeRecipeMaker::onBuildCreativeTab);
        }
    }

    public static ItemStack create() {
        ItemStack stack = new ItemStack(ModItems.RECIPE_MAKER.get());
        stack.set(ModDataComponentTypes.RECIPE_MAKER.get(), new RecipeMakerComponent(TYPE, true));
        return stack;
    }

    static boolean isKubeMaker(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(ModItems.RECIPE_MAKER.get())) {
            return false;
        }

        RecipeMakerComponent component = stack.get(ModDataComponentTypes.RECIPE_MAKER.get());
        return component != null && TYPE.equalsIgnoreCase(component.type());
    }

    static boolean isShapeless(ItemStack stack) {
        RecipeMakerComponent component = stack.get(ModDataComponentTypes.RECIPE_MAKER.get());
        return component == null || component.shapeless();
    }

    static Machine machineOf(BlockEntity tile) {
        if (tile instanceof EnderCrafterTileEntity) {
            return Machine.ENDER_CRAFTER;
        }

        if (tile instanceof FluxCrafterTileEntity) {
            return Machine.FLUX_CRAFTER;
        }

        if (tile instanceof BasicTableTileEntity || tile instanceof AdvancedTableTileEntity || tile instanceof EliteTableTileEntity
            || tile instanceof UltimateTableTileEntity || tile instanceof AutoTableTileEntity) {
            return Machine.TABLE;
        }

        if (tile instanceof CraftingCoreTileEntity) {
            return Machine.COMBINATION;
        }

        return null;
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack held = event.getItemStack();

        if (!isKubeMaker(held)) {
            return;
        }

        BlockEntity tile = event.getLevel().getBlockEntity(event.getPos());
        Machine machine = machineOf(tile);

        if (machine == null) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (!event.getLevel().isClientSide() && event.getEntity() instanceof ServerPlayer player) {
            InteractionHand other = event.getHand() == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

            try {
                KubeRecipeWriter.export(player, held, player.getItemInHand(other), tile, machine);
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Extended Crafting KubeJS recipe maker failed", ex);
                player.sendSystemMessage(KubeRecipeWriter.message("error", "Could not write the KubeJS recipe: %s", String.valueOf(ex.getMessage())));
            }
        }
    }

    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack held = event.getItemStack();

        if (!isKubeMaker(held) || event.getEntity().isCrouching()) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (event.getEntity() instanceof ServerPlayer player) {
            KubeRecipeMakerMenu.open(player, isShapeless(held));
        }
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().equals(ModCreativeModeTabs.CREATIVE_TAB.getKey()) || !ModFeatureFlags.RECIPE_MAKER.isEnabled()) {
            return;
        }

        ItemStack crafttweaker = new ItemStack(ModItems.RECIPE_MAKER.get());
        crafttweaker.set(ModDataComponentTypes.RECIPE_MAKER.get(), RecipeMakerComponent.crafttweaker());

        try {
            event.insertAfter(crafttweaker, create(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        } catch (Exception ex) {
            event.accept(create(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }

    enum Machine {
        TABLE("shaped_table", "shapeless_table"),
        ENDER_CRAFTER("shaped_ender_crafter", "shapeless_ender_crafter"),
        FLUX_CRAFTER("shaped_flux_crafter", "shapeless_flux_crafter"),
        COMBINATION("combination", "combination");

        final String shaped;
        final String shapeless;

        Machine(String shaped, String shapeless) {
            this.shaped = shaped;
            this.shapeless = shapeless;
        }
    }
}
