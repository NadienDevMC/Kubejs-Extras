package nadiendev.kjsinfinityextras.compat.farmingforblockheads;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;

import java.util.Optional;

public record MarketPayment(Ingredient ingredient, int count, Optional<Component> tooltip) {
    public static final Codec<MarketPayment> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(MarketPayment::ingredient),
        NeoForgeExtraCodecs.optionalFieldAlwaysWrite(ExtraCodecs.POSITIVE_INT, "count", 1).forGetter(MarketPayment::count),
        ComponentSerialization.CODEC.optionalFieldOf("tooltip").forGetter(MarketPayment::tooltip)
    ).apply(instance, MarketPayment::new));

    public MarketPayment(Ingredient ingredient, int count) {
        this(ingredient, count, Optional.empty());
    }
}
