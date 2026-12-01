package nadiendev.kjsinfinityextras.compat.apotheosis;

import dev.latvian.mods.kubejs.event.KubeEvent;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.AffixBuilder;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.AffixLootEntryBuilder;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.ApothDataBuilder;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.EliteBuilder;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.GearSetBuilder;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.GemBuilder;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.InvaderBuilder;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.RarityBuilder;
import nadiendev.kjsinfinityextras.compat.apotheosis.registry.RemovedEntry;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ApotheosisRegistryKubeEvent implements KubeEvent {
    private static final Map<String, Category> CATEGORIES = new LinkedHashMap<>();
    static final List<ApothDataBuilder> ALL = new ArrayList<>();

    private record Category(String folder, Function<ResourceLocation, ApothDataBuilder> factory) {
    }

    static {
        CATEGORIES.put("gems", new Category("gems", GemBuilder::new));
        CATEGORIES.put("affix_loot_entries", new Category("affix_loot_entries", AffixLootEntryBuilder::new));
        CATEGORIES.put("invaders", new Category("apothic_invaders", InvaderBuilder::new));
        CATEGORIES.put("elites", new Category("apothic_elites", EliteBuilder::new));
        CATEGORIES.put("gear_sets", new Category("gear_sets", GearSetBuilder::new));
        CATEGORIES.put("rarities", new Category("rarities", RarityBuilder::new));
        CATEGORIES.put("affixes", new Category("affixes", AffixBuilder::new));
    }

    public static List<String> categories() {
        return List.copyOf(CATEGORIES.keySet());
    }

    private final String category;

    public ApotheosisRegistryKubeEvent(String category) {
        this.category = category;
    }

    private Category category() {
        Category c = CATEGORIES.get(category);

        if (c == null) {
            throw new IllegalArgumentException("Unknown Apotheosis registry '" + category + "', expected one of " + CATEGORIES.keySet());
        }

        return c;
    }

    public ApothDataBuilder create(String name) {
        ApothDataBuilder builder = category().factory.apply(id(name));
        put(builder);
        return builder;
    }

    public void remove(String name) {
        put(new RemovedEntry(id(name), category().folder));
    }

    private static void put(ApothDataBuilder builder) {
        ALL.removeIf(b -> b.folder().equals(builder.folder()) && b.id.equals(builder.id));
        ALL.add(builder);
    }

    private static ResourceLocation id(String name) {
        return name.indexOf(':') >= 0 ? ResourceLocation.parse(name) : ResourceLocation.fromNamespaceAndPath("kubejs", name);
    }
}
