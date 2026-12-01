package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import dev.shadowsoffire.hostilenetworks.Hostile;
import dev.shadowsoffire.hostilenetworks.data.DataModelRegistry;
import dev.shadowsoffire.hostilenetworks.item.DataModelItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class HostileNetworksItems {
    private HostileNetworksItems() {
    }

    private static ResourceLocation modelId(String model) {
        return HnnJson.id(model, "hostilenetworks");
    }

    public static ItemStack prediction(String model) {
        return prediction(model, 1);
    }

    public static ItemStack prediction(String model, int count) {
        ItemStack stack = new ItemStack(Hostile.Items.PREDICTION, Math.max(1, count));
        DataModelItem.setStoredModel(stack, DataModelRegistry.INSTANCE.holder(modelId(model)));
        return stack;
    }

    public static ItemStack dataModel(String model) {
        return dataModel(model, 0);
    }

    public static ItemStack dataModel(String model, int data) {
        ItemStack stack = new ItemStack(Hostile.Items.DATA_MODEL);
        DataModelItem.setStoredModel(stack, DataModelRegistry.INSTANCE.holder(modelId(model)));

        if (data > 0) {
            DataModelItem.setData(stack, data);
        }

        return stack;
    }
}
