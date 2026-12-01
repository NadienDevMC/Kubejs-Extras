package nadiendev.kjsinfinityextras.compat.botanypotstiers;

import com.ultramega.botanypotstiers.common.impl.PotTier;
import dev.latvian.mods.kubejs.event.EventResult;
import dev.latvian.mods.kubejs.event.KubeEvent;
import nadiendev.kjsinfinityextras.compat.botanypots.KubeRegistration;
import net.minecraft.core.registries.Registries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BotanyPotsTiersRegistryKubeEvent implements KubeEvent {
    public static final List<String> CATEGORIES = List.of("tiers", "pots");

    private final String category;
    private final List<TieredPotBlockBuilder> created = new ArrayList<>();

    public BotanyPotsTiersRegistryKubeEvent(String category) {
        if (!CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("Unknown Botany Pots Tiers registry '" + category + "', expected one of " + CATEGORIES);
        }

        this.category = category;
    }

    public TieredPotBlockBuilder create(String name) {
        requireCategory("pots");
        TieredPotBlockBuilder builder = new TieredPotBlockBuilder(KubeRegistration.id(name, "botanypotstiers"));
        KubeRegistration.add(Registries.BLOCK, builder);
        created.add(builder);
        return builder;
    }

    public TierSettings modify(String tier) {
        requireCategory("tiers");
        return new TierSettings(PotTier.valueOf(tier.toUpperCase(Locale.ROOT)));
    }

    private void requireCategory(String expected) {
        if (!expected.equals(category)) {
            throw new IllegalStateException("This method is only available in BotanyPotsTiersEvents.registry('" + expected + "', ...)");
        }
    }

    @Override
    public void afterPosted(EventResult result) {
        created.forEach(KubeRegistration::addBlockItem);
    }
}
