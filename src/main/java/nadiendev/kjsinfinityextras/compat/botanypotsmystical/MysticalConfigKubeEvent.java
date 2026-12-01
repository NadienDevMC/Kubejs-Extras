package nadiendev.kjsinfinityextras.compat.botanypotsmystical;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.rhino.util.HideFromJS;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.darkhax.botanypotsmystical.common.impl.config.Config;
import net.darkhax.botanypotsmystical.common.impl.config.General;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MysticalConfigKubeEvent implements KubeEvent {
    public static final List<String> CATEGORIES = List.of("config");

    private static Boolean requireSoilTier;
    private static Boolean allowFertilizedEssenceDrops;
    private static Boolean allowSeedDrops;
    private static final Map<ResourceLocation, Integer> TIER_GROW_TIMES = new LinkedHashMap<>();

    private final String category;

    public MysticalConfigKubeEvent(String category) {
        if (!CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("Unknown Botany Pots Mystical registry '" + category + "', expected one of " + CATEGORIES);
        }

        this.category = category;
    }

    public MysticalConfigKubeEvent requireSoilTier(boolean value) {
        requireSoilTier = value;
        return this;
    }

    public MysticalConfigKubeEvent allowFertilizedEssenceDrops(boolean value) {
        allowFertilizedEssenceDrops = value;
        return this;
    }

    public MysticalConfigKubeEvent allowSeedDrops(boolean value) {
        allowSeedDrops = value;
        return this;
    }

    public MysticalConfigKubeEvent tierGrowTime(String tier, int ticks) {
        TIER_GROW_TIMES.put(tier.indexOf(':') >= 0 ? ResourceLocation.parse(tier) : ResourceLocation.fromNamespaceAndPath("mysticalagriculture", tier), Math.max(0, ticks));
        return this;
    }

    @HideFromJS
    public static void apply() {
        try {
            General general = Config.CONFIG.get();

            if (requireSoilTier != null) {
                general.require_soil_tier = requireSoilTier;
            }

            if (allowFertilizedEssenceDrops != null) {
                general.allow_fertilized_essence_drops = allowFertilizedEssenceDrops;
            }

            if (allowSeedDrops != null) {
                general.allow_seed_drops = allowSeedDrops;
            }

            for (Map.Entry<ResourceLocation, Integer> entry : TIER_GROW_TIMES.entrySet()) {
                CropTier tier = MysticalAgricultureAPI.getCropRegistry().getTierById(entry.getKey());

                if (tier == null) {
                    KubeJSInfinityExtras.LOGGER.error("Unknown Mystical Agriculture crop tier '{}'", entry.getKey());
                    continue;
                }

                Config.getTierConfig(tier).tier_tick_rate = entry.getValue();
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to apply Botany Pots Mystical config overrides", ex);
        }
    }
}
