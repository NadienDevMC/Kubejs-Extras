package nadiendev.kjsinfinityextras.compat.botania;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import velrondevs.botania.api.BotaniaRegistries;

import java.util.List;

public class BotaniaRegistryKubeEvent implements KubeEvent {
    public static final List<String> CATEGORIES = List.of("runes", "brews");

    private final String category;

    public BotaniaRegistryKubeEvent(String category) {
        this.category = category;
    }

    public Object create(String name) {
        ResourceLocation id = KubeRegistration.id(name);

        return switch (category) {
            case "runes" -> {
                var builder = new RuneItemBuilder(id);
                KubeRegistration.add(Registries.ITEM, builder);
                yield builder;
            }
            case "brews" -> {
                var builder = new BrewBuilder(id);
                KubeRegistration.add(BotaniaRegistries.BREWS, builder);
                yield builder;
            }
            default -> throw new IllegalArgumentException("Unknown Botania registry '" + category + "', expected one of " + CATEGORIES);
        };
    }
}
