package nadiendev.kjsinfinityextras.compat.enchanted;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class EnchantedRegistryKubeEvent implements KubeEvent {
    public static final List<String> CATEGORIES = List.of("chalks", "poppets", "brews", "rites");

    private final String category;

    public EnchantedRegistryKubeEvent(String category) {
        this.category = category;
    }

    public Object create(String name) {
        ResourceLocation id = KubeRegistration.id(name);

        return switch (category) {
            case "chalks" -> {
                var builder = new ChalkBlockBuilder(id);
                KubeRegistration.add(Registries.BLOCK, builder);
                KubeRegistration.add(Registries.ITEM, builder.itemBuilder);
                yield builder;
            }
            case "poppets" -> {
                var builder = new PoppetItemBuilder(id);
                KubeRegistration.add(Registries.ITEM, builder);
                yield builder;
            }
            case "brews" -> {
                var builder = new BrewItemBuilder(id);
                KubeRegistration.add(Registries.ITEM, builder);
                yield builder;
            }
            case "rites" -> {
                var builder = new RiteBuilder(id);
                RiteBuilder.ALL.removeIf(b -> b.id.equals(id));
                RiteBuilder.ALL.add(builder);
                yield builder;
            }
            default -> throw new IllegalArgumentException("Unknown Enchanted registry '" + category + "', expected one of " + CATEGORIES);
        };
    }
}
