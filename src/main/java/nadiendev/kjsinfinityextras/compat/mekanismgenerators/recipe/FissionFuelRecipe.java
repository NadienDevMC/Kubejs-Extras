package nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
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

import java.util.Optional;

public record FissionFuelRecipe(ChemicalStackIngredient input, ChemicalStack output, Optional<Double> heat) implements Recipe<RecipeInput> {
    public static final MapCodec<FissionFuelRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ChemicalStackIngredient.CODEC.fieldOf("input").forGetter(FissionFuelRecipe::input),
        ChemicalStack.CODEC.fieldOf("output").forGetter(FissionFuelRecipe::output),
        Codec.doubleRange(0.0, Double.MAX_VALUE).optionalFieldOf("heat").forGetter(FissionFuelRecipe::heat)
    ).apply(instance, FissionFuelRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FissionFuelRecipe> STREAM_CODEC = StreamCodec.composite(
        ChemicalStackIngredient.STREAM_CODEC, FissionFuelRecipe::input,
        ChemicalStack.STREAM_CODEC, FissionFuelRecipe::output,
        ByteBufCodecs.optional(ByteBufCodecs.DOUBLE), FissionFuelRecipe::heat,
        FissionFuelRecipe::new
    );

    public static double defaultHeat() {
        return MekanismGeneratorsConfig.generators.energyPerFissionFuel.get();
    }

    public double heatPerMb() {
        return heat.orElseGet(FissionFuelRecipe::defaultHeat);
    }

    public double wasteRatio() {
        long in = Math.max(1L, input.amount());
        return (double) output.getAmount() / in;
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
        return ReactorRecipeTypes.FISSION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ReactorRecipeTypes.FISSION_TYPE.get();
    }
}
