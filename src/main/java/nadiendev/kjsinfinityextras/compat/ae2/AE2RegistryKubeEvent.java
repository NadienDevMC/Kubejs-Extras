package nadiendev.kjsinfinityextras.compat.ae2;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class AE2RegistryKubeEvent implements KubeEvent {
    public static final List<String> CATEGORIES = List.of("storage_cells", "storage_components", "spatial_cells");

    private final String category;

    public AE2RegistryKubeEvent(String category) {
        this.category = category;
    }

    public ItemBuilder create(String name) {
        ResourceLocation id = KubeRegistration.id(name);

        ItemBuilder builder = switch (category) {
            case "storage_cells" -> new StorageCellItemBuilder(id);
            case "storage_components" -> new StorageComponentItemBuilder(id);
            case "spatial_cells" -> new SpatialCellItemBuilder(id);
            default -> throw new IllegalArgumentException("Unknown AE2 registry '" + category + "', expected one of " + CATEGORIES);
        };

        KubeRegistration.add(Registries.ITEM, builder);
        return builder;
    }
}
