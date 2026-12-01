package nadiendev.kjsinfinityextras.compat.agritechtwo;

import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record PlanterDropComponent(RecipeComponentType<?> type) implements RecipeComponent<PlanterDrop> {
    @Override
    public Codec<PlanterDrop> codec() {
        return PlanterDrop.CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.of(PlanterDrop.class).or(TypeInfo.STRING).or(TypeInfo.RAW_MAP);
    }

    private static final Pattern RANGE = Pattern.compile("^\\s*(\\d+)\\s*-\\s*(\\d+)\\s*x\\s+(.+)$");

    @Override
    public PlanterDrop wrap(RecipeScriptContext cx, Object from) {
        return wrapDrop(cx, from);
    }

    public static PlanterDrop wrapDrop(RecipeScriptContext cx, Object from) {
        if (from instanceof CharSequence text) {
            Matcher range = RANGE.matcher(text);

            if (range.matches()) {
                ItemStack stack = ItemStackComponent.ITEM_STACK.instance().wrap(cx, range.group(3).trim());
                int min = Integer.parseInt(range.group(1));
                int max = Integer.parseInt(range.group(2));
                return new PlanterDrop(stack.getItem(), min, Math.max(min, max), 1F);
            }
        }

        if (from instanceof PlanterDrop drop) {
            return drop;
        }

        if (from instanceof Map<?, ?> map && map.containsKey("item")) {
            ItemStack stack = ItemStackComponent.ITEM_STACK.instance().wrap(cx, map.get("item"));
            int min = intOf(map.get("min"), stack.getCount());
            int max = intOf(map.get("max"), Math.max(min, stack.getCount()));
            float chance = map.get("chance") instanceof Number number ? number.floatValue() : 1F;
            return new PlanterDrop(stack.getItem(), min, Math.max(min, max), chance);
        }

        ItemStack stack = ItemStackComponent.ITEM_STACK.instance().wrap(cx, from);
        return new PlanterDrop(stack.getItem(), stack.getCount(), stack.getCount(), 1F);
    }

    private static int intOf(Object value, int fallback) {
        return value instanceof Number number ? number.intValue() : fallback;
    }

    @Override
    public boolean isEmpty(PlanterDrop value) {
        return value == null || value.max() <= 0;
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, PlanterDrop value) {
        builder.append(BuiltInRegistries.ITEM.getKey(value.item()));
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
