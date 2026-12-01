package nadiendev.kjsinfinityextras.compat.ae2;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.crafting.Ingredient;

public record InscriberIngredients(Ingredient top, Ingredient middle, Ingredient bottom) {
    public static final Codec<InscriberIngredients> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Ingredient.CODEC.optionalFieldOf("top", Ingredient.EMPTY).forGetter(InscriberIngredients::top),
        Ingredient.CODEC_NONEMPTY.fieldOf("middle").forGetter(InscriberIngredients::middle),
        Ingredient.CODEC.optionalFieldOf("bottom", Ingredient.EMPTY).forGetter(InscriberIngredients::bottom)
    ).apply(instance, InscriberIngredients::new));

    public InscriberIngredients withTop(Ingredient value) {
        return new InscriberIngredients(value, middle, bottom);
    }

    public InscriberIngredients withMiddle(Ingredient value) {
        return new InscriberIngredients(top, value, bottom);
    }

    public InscriberIngredients withBottom(Ingredient value) {
        return new InscriberIngredients(top, middle, value);
    }
}
