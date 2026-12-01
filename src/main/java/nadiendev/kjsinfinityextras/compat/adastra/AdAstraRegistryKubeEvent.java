package nadiendev.kjsinfinityextras.compat.adastra;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdAstraRegistryKubeEvent implements KubeEvent {
    public static final String PLANETS = "planets";
    public static final List<String> CATEGORIES = List.of(PLANETS);

    private static final Map<ResourceLocation, PlanetBuilder> PLANET_BUILDERS = new LinkedHashMap<>();

    private final String category;

    public AdAstraRegistryKubeEvent(String category) {
        this.category = category;
    }

    public PlanetBuilder create(String id) {
        if (!PLANETS.equals(category)) {
            throw new IllegalArgumentException("Unknown Ad Astra registry '" + category + "', expected one of " + CATEGORIES);
        }

        ResourceLocation location = id.indexOf(':') >= 0 ? ResourceLocation.parse(id) : ResourceLocation.fromNamespaceAndPath("kubejs", id);
        return PLANET_BUILDERS.computeIfAbsent(location, PlanetBuilder::new);
    }

    @HideFromJS
    public static Map<ResourceLocation, PlanetBuilder> planets() {
        return PLANET_BUILDERS;
    }
}
