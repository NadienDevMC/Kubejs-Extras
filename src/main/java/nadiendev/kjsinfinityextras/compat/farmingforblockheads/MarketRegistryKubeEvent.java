package nadiendev.kjsinfinityextras.compat.farmingforblockheads;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

public class MarketRegistryKubeEvent implements KubeEvent {
    public static final String CATEGORIES = "market_categories";
    public static final String PRESETS = "market_presets";

    private static final Map<ResourceLocation, MarketCategoryBuilder> CATEGORY_BUILDERS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, MarketPresetBuilder> PRESET_BUILDERS = new LinkedHashMap<>();

    private final String target;

    public MarketRegistryKubeEvent(String target) {
        this.target = target;
    }

    public Object create(String id) {
        ResourceLocation location = parseId(id);

        return switch (target) {
            case CATEGORIES -> CATEGORY_BUILDERS.computeIfAbsent(location, MarketCategoryBuilder::new);
            case PRESETS -> PRESET_BUILDERS.computeIfAbsent(location, MarketPresetBuilder::new);
            default -> throw new IllegalArgumentException("Unknown Farming for Blockheads registry '" + target + "', expected '" + CATEGORIES + "' or '" + PRESETS + "'");
        };
    }

    @HideFromJS
    public static Map<ResourceLocation, MarketCategoryBuilder> categories() {
        return CATEGORY_BUILDERS;
    }

    @HideFromJS
    public static Map<ResourceLocation, MarketPresetBuilder> presets() {
        return PRESET_BUILDERS;
    }

    static ResourceLocation parseId(String id) {
        return id.indexOf(':') >= 0 ? ResourceLocation.parse(id) : ResourceLocation.fromNamespaceAndPath("kubejs", id);
    }
}
