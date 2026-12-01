package nadiendev.kjsinfinityextras.compat.agritechtwo;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;

public record PlanterDrop(Item item, int min, int max, float chance) {
    public static final Codec<PlanterDrop> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(PlanterDrop::item),
        NeoForgeExtraCodecs.optionalFieldAlwaysWrite(Codec.INT, "min", 1).forGetter(PlanterDrop::min),
        NeoForgeExtraCodecs.optionalFieldAlwaysWrite(Codec.INT, "max", 1).forGetter(PlanterDrop::max),
        NeoForgeExtraCodecs.optionalFieldAlwaysWrite(Codec.FLOAT, "chance", 1F).forGetter(PlanterDrop::chance)
    ).apply(instance, PlanterDrop::new));
}
