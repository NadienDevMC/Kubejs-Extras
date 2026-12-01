package nadiendev.kjsinfinityextras.compat.apotheosis;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.kubejs.util.OpsContainer;
import dev.latvian.mods.rhino.type.TypeInfo;
import dev.shadowsoffire.apotheosis.util.AffixItemIngredient;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;

public record ApothIngredientComponent(RecipeComponentType<?> type) implements RecipeComponent<Ingredient> {
    public static final RecipeComponentType<Ingredient> APOTH_INGREDIENT =
        RecipeComponentType.unit(KubeJSInfinityExtras.id("apotheosis_ingredient"), ApothIngredientComponent::new);

    private static IngredientComponent delegate() {
        return (IngredientComponent) IngredientComponent.INGREDIENT.instance();
    }

    @Override
    public Codec<Ingredient> codec() {
        return delegate().codec();
    }

    @Override
    public TypeInfo typeInfo() {
        return delegate().typeInfo();
    }

    @Override
    public boolean hasPriority(RecipeMatchContext cx, Object from) {
        return delegate().hasPriority(cx, from);
    }

    @Override
    public Ingredient wrap(RecipeScriptContext cx, Object from) {
        return delegate().wrap(cx, from);
    }

    @Override
    public boolean isEmpty(Ingredient value) {
        if (value == null) {
            return true;
        }

        return !value.isCustom() && delegate().isEmpty(value);
    }

    @Override
    public boolean matches(RecipeMatchContext cx, Ingredient value, ReplacementMatchInfo match) {
        try {
            return delegate().matches(cx, value, match);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, Ingredient value) {
        ICustomIngredient custom = value.getCustomIngredient();

        if (custom instanceof AffixItemIngredient affix) {
            builder.append(KubeJSInfinityExtras.id("affix_" + affixRarityPath(affix)));
            return;
        }

        if (custom != null) {
            return;
        }

        delegate().buildUniqueId(builder, value);
    }

    @Override
    public String toString(OpsContainer ops, Ingredient value) {
        if (value.isCustom()) {
            return codec().encodeStart(JsonOps.INSTANCE, value).result().map(Object::toString).orElse("<custom ingredient>");
        }

        return delegate().toString(ops, value);
    }

    private static String affixRarityPath(AffixItemIngredient affix) {
        return codecRarity(affix).replace(':', '_').replace('/', '_');
    }

    private static String codecRarity(AffixItemIngredient affix) {
        return AffixItemIngredient.CODEC.codec().encodeStart(JsonOps.INSTANCE, affix).result()
            .filter(json -> json.isJsonObject() && json.getAsJsonObject().has("rarity"))
            .map(json -> json.getAsJsonObject().get("rarity").getAsString())
            .orElse("unknown");
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
