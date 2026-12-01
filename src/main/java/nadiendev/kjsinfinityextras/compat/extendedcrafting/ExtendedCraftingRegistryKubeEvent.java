package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class ExtendedCraftingRegistryKubeEvent implements KubeEvent {
    public static final List<String> CATEGORIES = List.of("singularities", "catalysts", "components");

    private final String category;

    public ExtendedCraftingRegistryKubeEvent(String category) {
        this.category = category;
    }

    public Object create(String name) {
        ResourceLocation id = KubeRegistration.id(name);

        return switch (category) {
            case "singularities" -> {
                SingularityBuilder builder = new SingularityBuilder(id);
                SingularityBuilder.ALL.removeIf(b -> b.id.equals(id));
                SingularityBuilder.ALL.add(builder);
                yield builder;
            }
            case "catalysts" -> {
                var builder = new EcItemBuilder.Catalyst(id);
                KubeRegistration.add(Registries.ITEM, builder);
                yield builder;
            }
            case "components" -> {
                var builder = new EcItemBuilder.Component(id);
                KubeRegistration.add(Registries.ITEM, builder);
                yield builder;
            }
            default -> throw new IllegalArgumentException("Unknown Extended Crafting registry '" + category + "', expected one of " + CATEGORIES);
        };
    }
}
