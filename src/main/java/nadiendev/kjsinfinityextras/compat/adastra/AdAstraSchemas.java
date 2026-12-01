package nadiendev.kjsinfinityextras.compat.adastra;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.ResourceKeyComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.util.IntBounds;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.CompoundFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SingleFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.TagFluidIngredient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public interface AdAstraSchemas {
    String CSL_BASE_TYPE = "common_storage_lib_resources:base";

    Codec<FluidIngredient> CSL_FLUID_VALUE = Codec.either(
        RecordCodecBuilder.<Holder<Fluid>>create(i -> i.group(BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("fluid").forGetter(h -> h)).apply(i, h -> h)),
        RecordCodecBuilder.<TagKey<Fluid>>create(i -> i.group(TagKey.codec(Registries.FLUID).fieldOf("tag").forGetter(t -> t)).apply(i, t -> t))
    ).flatXmap(
        either -> DataResult.success(either.map(SingleFluidIngredient::new, TagFluidIngredient::new)),
        ingredient -> {
            if (ingredient instanceof SingleFluidIngredient single) {
                return DataResult.success(Either.left(single.fluid()));
            } else if (ingredient instanceof TagFluidIngredient tag) {
                return DataResult.success(Either.right(tag.tag()));
            }

            return DataResult.error(() -> "Unsupported fluid ingredient for Ad Astra: " + ingredient);
        }
    );

    Codec<FluidIngredient> CSL_FLUID_VALUES = Codec.either(CSL_FLUID_VALUE.listOf(), CSL_FLUID_VALUE).xmap(
        either -> either.map(list -> list.size() == 1 ? list.getFirst() : CompoundFluidIngredient.of(list), value -> value),
        AdAstraSchemas::splitFluidIngredient
    );

    private static Either<List<FluidIngredient>, FluidIngredient> splitFluidIngredient(FluidIngredient ingredient) {
        if (ingredient instanceof SingleFluidIngredient || ingredient instanceof TagFluidIngredient) {
            return Either.right(ingredient);
        }

        List<FluidIngredient> values = new ArrayList<>();

        if (ingredient instanceof CompoundFluidIngredient compound) {
            for (FluidIngredient child : compound.children()) {
                if (child instanceof SingleFluidIngredient || child instanceof TagFluidIngredient) {
                    values.add(child);
                } else {
                    Arrays.stream(child.getStacks()).forEach(stack -> values.add(new SingleFluidIngredient(stack.getFluidHolder())));
                }
            }
        } else {
            Arrays.stream(ingredient.getStacks()).forEach(stack -> values.add(new SingleFluidIngredient(stack.getFluidHolder())));
        }

        return Either.left(values);
    }

    Codec<SizedFluidIngredient> CSL_SIZED_FLUID_INGREDIENT = RecordCodecBuilder.create(i -> i.group(
        Codec.STRING.fieldOf("type").orElse(CSL_BASE_TYPE).forGetter(s -> CSL_BASE_TYPE),
        CSL_FLUID_VALUES.fieldOf("values").forGetter(SizedFluidIngredient::ingredient),
        Codec.INT.fieldOf("amount").orElse(1000).forGetter(SizedFluidIngredient::amount)
    ).apply(i, (type, ingredient, amount) -> new SizedFluidIngredient(ingredient, amount)));

    RecipeKey<ItemStack> ITEM_RESULT = ItemStackComponent.ITEM_STACK.outputKey("result");
    RecipeKey<FluidStack> FLUID_RESULT = FluidStackComponent.FLUID_STACK.outputKey("result");
    RecipeKey<Ingredient> INGREDIENT = IngredientComponent.INGREDIENT.inputKey("ingredient");
    RecipeKey<SizedFluidIngredient> FLUID_INPUT = SizedFluidIngredientComponent.FLAT.instance().withCodec(CSL_SIZED_FLUID_INGREDIENT).inputKey("input");

    private static RecipeKey<Integer> cookingTime(int def) {
        return NumberComponent.INT.min(1).otherKey("cookingtime").optional(def).alwaysWrite().functionNames("cookingTime", "time", "ticks");
    }

    private static RecipeKey<Integer> energy(int def) {
        return NumberComponent.INT.min(0).otherKey("energy").optional(def).alwaysWrite().functionNames("energy", "energyPerTick");
    }

    RecipeKey<Integer> COMPRESSING_TIME = cookingTime(100);
    RecipeKey<Integer> COMPRESSING_ENERGY = energy(20);

    RecipeSchema COMPRESSING = new RecipeSchema(ITEM_RESULT, INGREDIENT, COMPRESSING_TIME, COMPRESSING_ENERGY)
        .constructor(ITEM_RESULT, INGREDIENT)
        .constructor(ITEM_RESULT, INGREDIENT, COMPRESSING_TIME, COMPRESSING_ENERGY)
        .uniqueId(ITEM_RESULT);

    RecipeKey<List<Ingredient>> ALLOYING_INGREDIENTS = IngredientComponent.INGREDIENT.instance().asList()
        .withBounds(new IntBounds(1, 4))
        .inputKey("ingredients");
    RecipeKey<Integer> ALLOYING_TIME = cookingTime(100);
    RecipeKey<Integer> ALLOYING_ENERGY = energy(20);

    RecipeSchema ALLOYING = new RecipeSchema(ITEM_RESULT, ALLOYING_INGREDIENTS, ALLOYING_TIME, ALLOYING_ENERGY)
        .constructor(ITEM_RESULT, ALLOYING_INGREDIENTS)
        .constructor(ITEM_RESULT, ALLOYING_INGREDIENTS, ALLOYING_TIME, ALLOYING_ENERGY)
        .uniqueId(ITEM_RESULT);

    RecipeKey<Integer> CRYO_TIME = cookingTime(120);
    RecipeKey<Integer> CRYO_ENERGY = energy(40);

    RecipeSchema CRYO_FREEZING = new RecipeSchema(FLUID_RESULT, INGREDIENT, CRYO_TIME, CRYO_ENERGY)
        .constructor(FLUID_RESULT, INGREDIENT)
        .constructor(FLUID_RESULT, INGREDIENT, CRYO_TIME, CRYO_ENERGY)
        .uniqueId(FLUID_RESULT);

    RecipeKey<Integer> FLUID_TIME = cookingTime(1);
    RecipeKey<Integer> FLUID_ENERGY = energy(30);

    RecipeSchema FLUID_TO_FLUID = new RecipeSchema(FLUID_RESULT, FLUID_INPUT, FLUID_TIME, FLUID_ENERGY)
        .constructor(FLUID_RESULT, FLUID_INPUT)
        .constructor(FLUID_RESULT, FLUID_INPUT, FLUID_TIME, FLUID_ENERGY)
        .uniqueId(FLUID_RESULT);

    int NASA_WORKBENCH_SLOTS = 14;
    RecipeKey<List<Ingredient>> NASA_INGREDIENTS = IngredientComponent.INGREDIENT.instance().asList()
        .withBounds(new IntBounds(NASA_WORKBENCH_SLOTS, NASA_WORKBENCH_SLOTS))
        .inputKey("ingredients");

    RecipeSchema NASA_WORKBENCH = new RecipeSchema(ITEM_RESULT, NASA_INGREDIENTS)
        .constructor(ITEM_RESULT, NASA_INGREDIENTS)
        .uniqueId(ITEM_RESULT);

    RecipeKey<ResourceKey<Level>> DIMENSION = ResourceKeyComponent.DIMENSION.otherKey("dimension");
    RecipeKey<List<SizedIngredient>> STATION_INGREDIENTS = SizedIngredientComponent.SIZED_INGREDIENT.instance().asList().inputKey("ingredients");
    RecipeKey<String> STRUCTURE = StringComponent.ID.otherKey("structure").optional("ad_astra:space_station").alwaysWrite().functionNames("structure");

    RecipeSchema SPACE_STATION = new RecipeSchema(DIMENSION, STATION_INGREDIENTS, STRUCTURE)
        .constructor(DIMENSION, STATION_INGREDIENTS)
        .constructor(DIMENSION, STATION_INGREDIENTS, STRUCTURE)
        .uniqueId(DIMENSION);
}
