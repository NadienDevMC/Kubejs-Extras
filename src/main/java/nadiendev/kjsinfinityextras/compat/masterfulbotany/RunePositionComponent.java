package nadiendev.kjsinfinityextras.compat.masterfulbotany;

import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.world.item.crafting.Ingredient;
import velrondevs.masterfulbotany.common.crafting.RuneRitualRecipe.RunePosition;

import java.util.List;
import java.util.Map;

public record RunePositionComponent(RecipeComponentType<?> type) implements RecipeComponent<RunePosition> {
    public static final RecipeComponentType<RunePosition> RUNE_POSITION =
        RecipeComponentType.unit(KubeJSInfinityExtras.id("masterfulbotany_rune_position"), RunePositionComponent::new);

    @Override
    public Codec<RunePosition> codec() {
        return RunePosition.CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.RAW_MAP.or(TypeInfo.RAW_LIST);
    }

    @Override
    public RunePosition wrap(RecipeScriptContext cx, Object from) {
        if (from instanceof RunePosition position) {
            return position;
        }

        if (from instanceof Map<?, ?> map) {
            Object consume = map.get("consume");
            return create(cx, map.get("rune"), map.get("x"), map.get("z"), consume != null && Boolean.parseBoolean(String.valueOf(consume)));
        }

        if (from instanceof List<?> list && list.size() >= 3) {
            boolean consume = list.size() > 3 && Boolean.parseBoolean(String.valueOf(list.get(3)));
            return create(cx, list.get(0), list.get(1), list.get(2), consume);
        }

        throw new IllegalArgumentException("Invalid rune position " + from + ", expected {rune, x, z, consume?} or [rune, x, z, consume?]");
    }

    static RunePosition create(RecipeScriptContext cx, Object rune, Object x, Object z, boolean consume) {
        Ingredient ingredient = IngredientComponent.INGREDIENT.instance().wrap(cx, rune);
        return new RunePosition(ingredient, toInt(x), toInt(z), consume);
    }

    private static int toInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }

        return (int) Double.parseDouble(String.valueOf(value));
    }

    @Override
    public boolean isEmpty(RunePosition value) {
        return value == null;
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
