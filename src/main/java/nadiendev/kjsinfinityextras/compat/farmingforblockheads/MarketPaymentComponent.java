package nadiendev.kjsinfinityextras.compat.farmingforblockheads;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.Map;
import java.util.Optional;

public record MarketPaymentComponent(RecipeComponentType<?> type) implements RecipeComponent<MarketPayment> {
    public static final RecipeComponentType<MarketPayment> TYPE = RecipeComponentType.unit(KubeJSInfinityExtras.id("farmingforblockheads_payment"), MarketPaymentComponent::new);

    @Override
    public Codec<MarketPayment> codec() {
        return MarketPayment.CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.of(MarketPayment.class).or(TypeInfo.STRING).or(TypeInfo.RAW_MAP);
    }

    @Override
    public MarketPayment wrap(RecipeScriptContext cx, Object from) {
        if (from instanceof MarketPayment payment) {
            return payment;
        }

        if (from instanceof Map<?, ?> map && map.containsKey("ingredient")) {
            Ingredient ingredient = IngredientComponent.INGREDIENT.instance().wrap(cx, map.get("ingredient"));
            Object countValue = map.get("count");
            int count = countValue instanceof Number number ? number.intValue() : 1;
            Optional<Component> tooltip = Optional.ofNullable(map.get("tooltip")).map(value -> toComponent(cx, value));
            return new MarketPayment(ingredient, count, tooltip);
        }

        SizedIngredient sized = SizedIngredientComponent.FLAT.instance().wrap(cx, from);
        return new MarketPayment(sized.ingredient(), sized.count());
    }

    static Component toComponent(RecipeScriptContext cx, Object value) {
        if (value instanceof Component component) {
            return component;
        }

        if (value instanceof CharSequence text) {
            return Component.literal(text.toString());
        }

        JsonElement json = JsonUtils.of(cx.cx(), value);
        return ComponentSerialization.CODEC.parse(cx.ops().json(), json).getOrThrow();
    }

    @Override
    public boolean isEmpty(MarketPayment value) {
        return value == null || value.ingredient().isEmpty();
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
