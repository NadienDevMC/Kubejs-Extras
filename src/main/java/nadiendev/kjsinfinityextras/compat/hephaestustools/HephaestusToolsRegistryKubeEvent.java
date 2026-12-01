package nadiendev.kjsinfinityextras.compat.hephaestustools;

import dev.latvian.mods.kubejs.event.KubeEvent;
import nadiendev.kjsinfinityextras.compat.hephaestus.HephaestusJson;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

public class HephaestusToolsRegistryKubeEvent implements KubeEvent {
    public static final List<String> CATEGORIES = List.of("materials", "tiers", "traits", "tool_traits", "modifiers");
    static final String NS = "hephaestus_tools";

    private final String category;

    public HephaestusToolsRegistryKubeEvent(String category) {
        this.category = category;
    }

    public Object create(String name) {
        ResourceLocation id = HephaestusJson.id(name, NS);

        return switch (category) {
            case "materials" -> put(MaterialBuilder.ALL, id, new MaterialBuilder(id));
            case "tiers" -> put(TierBuilder.ALL, id, new TierBuilder(id));
            case "traits" -> put(TraitBuilder.ALL, id, new TraitBuilder(id));
            case "tool_traits" -> put(ToolTraitsBuilder.ALL, id, new ToolTraitsBuilder(id));
            case "modifiers" -> put(ModifierBuilder.ALL, id, new ModifierBuilder(id));
            default -> {
                HephaestusJson.error("Unknown HephaestusToolsEvents.registry category '" + category + "', expected one of " + CATEGORIES);
                yield null;
            }
        };
    }

    private static <T> T put(Map<ResourceLocation, T> map, ResourceLocation id, T builder) {
        map.put(id, builder);
        return builder;
    }
}
