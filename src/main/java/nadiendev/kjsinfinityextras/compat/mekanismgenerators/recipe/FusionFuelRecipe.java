package nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record FusionFuelRecipe(ChemicalStack fuel, ChemicalStack secondFuel, double energy) implements Recipe<RecipeInput> {
    public static final MapCodec<FusionFuelRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ChemicalStack.CODEC.fieldOf("fuel").forGetter(FusionFuelRecipe::fuel),
        ChemicalStack.CODEC.optionalFieldOf("second_fuel", ChemicalStack.EMPTY).forGetter(FusionFuelRecipe::secondFuel),
        Codec.doubleRange(0.0, Double.MAX_VALUE).optionalFieldOf("energy", 1.0).forGetter(FusionFuelRecipe::energy)
    ).apply(instance, FusionFuelRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FusionFuelRecipe> STREAM_CODEC = StreamCodec.composite(
        ChemicalStack.STREAM_CODEC, FusionFuelRecipe::fuel,
        ChemicalStack.OPTIONAL_STREAM_CODEC, FusionFuelRecipe::secondFuel,
        ByteBufCodecs.DOUBLE, FusionFuelRecipe::energy,
        FusionFuelRecipe::new
    );

    public boolean hasSecondFuel() {
        return !secondFuel.isEmpty();
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ReactorRecipeTypes.FUSION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ReactorRecipeTypes.FUSION_TYPE.get();
    }
}
