package nadiendev.kjsinfinityextras.compat.curios;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CuriosBindings {
    private static final ResourceLocation SCRIPT_MODIFIER = ResourceLocation.fromNamespaceAndPath("kjsinfinityextras", "script");

    private CuriosBindings() {
    }

    private static Optional<ICuriosItemHandler> inventory(LivingEntity entity) {
        return entity == null ? Optional.empty() : CuriosApi.getCuriosInventory(entity);
    }

    private static Optional<ICurioStacksHandler> stacks(LivingEntity entity, String slot) {
        String id = slot == null ? "" : CuriosRegistryKubeEvent.parseId(slot).getPath();
        Optional<ICurioStacksHandler> handler = inventory(entity).flatMap(inv -> inv.getStacksHandler(id));

        if (handler.isEmpty() && entity != null) {
            ConsoleJS.SERVER.warn("Curios: " + entity.getName().getString() + " has no '" + id + "' slot");
        }

        return handler;
    }

    public static int getScriptSlots(LivingEntity entity, String slot) {
        return stacks(entity, slot)
            .map(h -> h.getModifiers().get(SCRIPT_MODIFIER))
            .map(m -> (int) m.amount())
            .orElse(0);
    }

    public static void setSlots(LivingEntity entity, String slot, int amount) {
        String id = slot == null ? "" : CuriosRegistryKubeEvent.parseId(slot).getPath();

        if (stacks(entity, id).isEmpty()) {
            return;
        }

        inventory(entity).ifPresent(inv -> {
            inv.removeSlotModifier(id, SCRIPT_MODIFIER);

            if (amount != 0) {
                inv.addPermanentSlotModifier(id, SCRIPT_MODIFIER, amount, AttributeModifier.Operation.ADD_VALUE);
            }
        });
    }

    public static void addSlots(LivingEntity entity, String slot, int amount) {
        setSlots(entity, slot, getScriptSlots(entity, slot) + amount);
    }

    public static void removeSlots(LivingEntity entity, String slot, int amount) {
        setSlots(entity, slot, getScriptSlots(entity, slot) - amount);
    }

    public static void resetSlots(LivingEntity entity, String slot) {
        setSlots(entity, slot, 0);
    }

    public static int getSlotCount(LivingEntity entity, String slot) {
        return stacks(entity, slot).map(ICurioStacksHandler::getSlots).orElse(0);
    }

    public static List<String> getSlotTypes(LivingEntity entity) {
        return inventory(entity).map(inv -> List.copyOf(inv.getCurios().keySet())).orElse(List.of());
    }

    public static boolean isEquipped(LivingEntity entity, String item) {
        Item resolved = item(item);
        return resolved != null && inventory(entity).map(inv -> inv.isEquipped(resolved)).orElse(false);
    }

    public static ItemStack findFirst(LivingEntity entity, String item) {
        Item resolved = item(item);

        if (resolved == null) {
            return ItemStack.EMPTY;
        }

        return inventory(entity).flatMap(inv -> inv.findFirstCurio(resolved)).map(SlotResult::stack).orElse(ItemStack.EMPTY);
    }

    public static List<ItemStack> getEquipped(LivingEntity entity, String slot) {
        List<ItemStack> list = new ArrayList<>();
        stacks(entity, slot).ifPresent(h -> {
            for (int i = 0; i < h.getSlots(); i++) {
                list.add(h.getStacks().getStackInSlot(i));
            }
        });
        return list;
    }

    public static List<ItemStack> getAllEquipped(LivingEntity entity) {
        List<ItemStack> list = new ArrayList<>();
        inventory(entity).ifPresent(inv -> {
            for (ICurioStacksHandler h : inv.getCurios().values()) {
                for (int i = 0; i < h.getSlots(); i++) {
                    ItemStack stack = h.getStacks().getStackInSlot(i);

                    if (!stack.isEmpty()) {
                        list.add(stack);
                    }
                }
            }
        });
        return list;
    }

    public static void setEquipped(LivingEntity entity, String slot, int index, ItemStack stack) {
        String id = slot == null ? "" : CuriosRegistryKubeEvent.parseId(slot).getPath();
        int count = getSlotCount(entity, id);

        if (index < 0 || index >= count) {
            ConsoleJS.SERVER.warn("Curios setEquipped: '" + id + "' has no slot " + index + " (" + count + " slots)");
            return;
        }

        inventory(entity).ifPresent(inv -> inv.setEquippedCurio(id, index, stack == null ? ItemStack.EMPTY : stack.copy()));
    }

    private static Item item(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id == null ? "" : id);

        if (location == null || !BuiltInRegistries.ITEM.containsKey(location)) {
            ConsoleJS.SERVER.warn("Curios: unknown item '" + id + "'");
            return null;
        }

        return BuiltInRegistries.ITEM.get(location);
    }
}
