package nadiendev.kjsinfinityextras.compat.mekanismcommon;

import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.rhino.type.TypeInfo;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.chemical.ChemicalIngredient;
import mekanism.api.recipes.ingredients.chemical.TagChemicalIngredient;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.Holder;

import java.util.List;

public final class MekanismChemicalComponents {
    private MekanismChemicalComponents() {
    }

    static boolean isChemicalLike(Object from) {
        return from instanceof Chemical || from instanceof ChemicalStack || from instanceof ChemicalIngredient || from instanceof ChemicalStackIngredient;
    }

    public record StackComponent(RecipeComponentType<?> type) implements RecipeComponent<ChemicalStack> {
        @Override
        public Codec<ChemicalStack> codec() {
            return ChemicalStack.CODEC;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.of(ChemicalStack.class).or(TypeInfo.STRING).or(TypeInfo.RAW_MAP);
        }

        @Override
        public boolean hasPriority(RecipeMatchContext cx, Object from) {
            return isChemicalLike(from);
        }

        @Override
        public ChemicalStack wrap(RecipeScriptContext cx, Object from) {
            return MekanismChemicalParsing.stack(cx.cx(), from);
        }

        @Override
        public boolean isEmpty(ChemicalStack value) {
            return value == null || value.isEmpty();
        }

        @Override
        public void buildUniqueId(UniqueIdBuilder builder, ChemicalStack value) {
            value.getChemicalHolder().unwrapKey().ifPresent(key -> builder.append(key.location()));
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    public record StackIngredientComponent(RecipeComponentType<?> type) implements RecipeComponent<ChemicalStackIngredient> {
        @Override
        public Codec<ChemicalStackIngredient> codec() {
            return ChemicalStackIngredient.CODEC;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.of(ChemicalStackIngredient.class).or(TypeInfo.STRING).or(TypeInfo.RAW_MAP);
        }

        @Override
        public boolean hasPriority(RecipeMatchContext cx, Object from) {
            return isChemicalLike(from);
        }

        @Override
        public ChemicalStackIngredient wrap(RecipeScriptContext cx, Object from) {
            return MekanismChemicalParsing.stackIngredient(cx.cx(), from);
        }

        @Override
        public boolean isEmpty(ChemicalStackIngredient value) {
            return value == null || value.ingredient().isEmpty();
        }

        @Override
        public void buildUniqueId(UniqueIdBuilder builder, ChemicalStackIngredient value) {
            if (value.ingredient() instanceof TagChemicalIngredient tag) {
                builder.append(tag.tag().location());
            } else {
                List<Holder<Chemical>> holders = value.ingredient().getChemicalHolders();

                if (!holders.isEmpty()) {
                    holders.getFirst().unwrapKey().ifPresent(key -> builder.append(key.location()));
                }
            }
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    public static final RecipeComponentType<ChemicalStack> CHEMICAL_STACK =
        RecipeComponentType.unit(KubeJSInfinityExtras.id("mekanism_chemical_stack"), StackComponent::new);

    public static final RecipeComponentType<ChemicalStackIngredient> CHEMICAL_STACK_INGREDIENT =
        RecipeComponentType.unit(KubeJSInfinityExtras.id("mekanism_chemical_stack_ingredient"), StackIngredientComponent::new);

    private static Object registeredIn;

    public static synchronized void register(RecipeComponentTypeRegistry registry) {
        if (registeredIn == registry) {
            return;
        }

        registeredIn = registry;
        registry.register(CHEMICAL_STACK);
        registry.register(CHEMICAL_STACK_INGREDIENT);
    }
}
