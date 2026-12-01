package nadiendev.kjsinfinityextras.compat.ae2;

import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.world.item.crafting.Ingredient;

public record InscriberIngredientsComponent(RecipeComponentType<?> type) implements RecipeComponent<InscriberIngredients> {
    public static final RecipeComponentType<InscriberIngredients> TYPE = RecipeComponentType.unit(KubeJSInfinityExtras.id("ae2_inscriber_ingredients"), InscriberIngredientsComponent::new);

    private static RecipeComponent<Ingredient> ingredient() {
        return IngredientComponent.INGREDIENT.instance();
    }

    @Override
    public Codec<InscriberIngredients> codec() {
        return InscriberIngredients.CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.of(InscriberIngredients.class).or(ingredient().typeInfo());
    }

    @Override
    public InscriberIngredients wrap(RecipeScriptContext cx, Object from) {
        if (from instanceof InscriberIngredients value) {
            return value;
        }

        return new InscriberIngredients(Ingredient.EMPTY, ingredient().wrap(cx, from), Ingredient.EMPTY);
    }

    @Override
    public boolean matches(RecipeMatchContext cx, InscriberIngredients value, ReplacementMatchInfo match) {
        return ingredient().matches(cx, value.middle(), match)
            || !value.top().isEmpty() && ingredient().matches(cx, value.top(), match)
            || !value.bottom().isEmpty() && ingredient().matches(cx, value.bottom(), match);
    }

    @Override
    public InscriberIngredients replace(RecipeScriptContext cx, InscriberIngredients original, ReplacementMatchInfo match, Object with) {
        Ingredient top = original.top().isEmpty() ? original.top() : ingredient().replace(cx, original.top(), match, with);
        Ingredient middle = ingredient().replace(cx, original.middle(), match, with);
        Ingredient bottom = original.bottom().isEmpty() ? original.bottom() : ingredient().replace(cx, original.bottom(), match, with);
        return new InscriberIngredients(top, middle, bottom);
    }

    @Override
    public boolean isEmpty(InscriberIngredients value) {
        return value == null || value.middle().isEmpty();
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
