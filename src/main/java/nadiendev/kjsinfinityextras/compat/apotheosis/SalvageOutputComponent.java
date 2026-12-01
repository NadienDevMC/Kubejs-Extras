package nadiendev.kjsinfinityextras.compat.apotheosis;

import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.rhino.type.TypeInfo;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingRecipe.OutputData;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record SalvageOutputComponent(RecipeComponentType<?> type) implements RecipeComponent<OutputData> {
    public static final RecipeComponentType<OutputData> SALVAGE_OUTPUT =
        RecipeComponentType.unit(KubeJSInfinityExtras.id("apotheosis_salvage_output"), SalvageOutputComponent::new);

    private static final Pattern RANGED = Pattern.compile("^(\\d+)\\s*-\\s*(\\d+)\\s*x\\s+(.+)$");
    private static final Pattern COUNTED = Pattern.compile("^(\\d+)\\s*x\\s+(.+)$");

    @Override
    public Codec<OutputData> codec() {
        return OutputData.CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.STRING.or(TypeInfo.RAW_MAP).or(TypeInfo.RAW_LIST);
    }

    @Override
    public OutputData wrap(RecipeScriptContext cx, Object from) {
        if (from instanceof OutputData data) {
            return data;
        }

        if (from instanceof Map<?, ?> map) {
            Object item = map.containsKey("item") ? map.get("item") : map.get("stack");
            return create(cx, item, map.containsKey("min") ? map.get("min") : 1, map.containsKey("max") ? map.get("max") : 1);
        }

        if (from instanceof List<?> list && list.size() >= 3) {
            return create(cx, list.get(0), list.get(1), list.get(2));
        }

        if (from instanceof CharSequence sequence) {
            String s = sequence.toString().trim();
            Matcher ranged = RANGED.matcher(s);

            if (ranged.matches()) {
                return create(cx, ranged.group(3).trim(), ranged.group(1), ranged.group(2));
            }

            Matcher counted = COUNTED.matcher(s);

            if (counted.matches()) {
                return create(cx, counted.group(2).trim(), 1, counted.group(1));
            }

            return create(cx, s, 1, 1);
        }

        ItemStack stack = ItemStackComponent.ITEM_STACK.instance().wrap(cx, from);
        return new OutputData(stack.copyWithCount(1), 1, Math.max(1, stack.getCount()));
    }

    static OutputData create(RecipeScriptContext cx, Object item, Object min, Object max) {
        ItemStack stack = ItemStackComponent.ITEM_STACK.instance().wrap(cx, item);
        return new OutputData(stack.copyWithCount(1), toInt(min), Math.max(1, toInt(max)));
    }

    private static int toInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }

        return (int) Double.parseDouble(String.valueOf(value));
    }

    @Override
    public boolean isEmpty(OutputData value) {
        return value == null || value.stack().isEmpty();
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
