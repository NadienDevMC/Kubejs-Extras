package nadiendev.kjsinfinityextras.compat.apotheosis;

import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.apotheosis.socket.gem.Gem;
import dev.shadowsoffire.apotheosis.socket.gem.GemRegistry;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import dev.shadowsoffire.apotheosis.util.AffixItemIngredient;
import dev.shadowsoffire.apotheosis.util.GemIngredient;
import dev.shadowsoffire.apotheosis.util.SpawnEggIngredient;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ApotheosisIngredients {
    private ApotheosisIngredients() {
    }

    public static Ingredient affixItem(String rarity) {
        return new AffixItemIngredient(RarityRegistry.INSTANCE.holder(id(rarity))).toVanilla();
    }

    public static Ingredient gem(String purity) {
        return new GemIngredient(purity(purity)).toVanilla();
    }

    public static Ingredient gem(String purity, String... gems) {
        List<DynamicHolder<Gem>> holders = new ArrayList<>();

        for (String gem : gems) {
            holders.add(GemRegistry.INSTANCE.holder(id(gem)));
        }

        return new GemIngredient(holders, purity(purity)).toVanilla();
    }

    public static Ingredient spawnEgg() {
        return SpawnEggIngredient.INSTANCE.toVanilla();
    }

    private static Purity purity(String purity) {
        return Purity.valueOf(purity.toUpperCase(Locale.ROOT));
    }

    private static ResourceLocation id(String id) {
        return id.indexOf(':') >= 0 ? ResourceLocation.parse(id) : ResourceLocation.fromNamespaceAndPath("apotheosis", id);
    }
}
