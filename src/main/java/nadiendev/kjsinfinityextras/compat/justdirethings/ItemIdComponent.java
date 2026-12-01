package nadiendev.kjsinfinityextras.compat.justdirethings;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.ItemMatch;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public record ItemIdComponent(RecipeComponentType<?> type) implements RecipeComponent<Item> {
    public static final RecipeComponentType<Item> TYPE = RecipeComponentType.unit(KubeJSInfinityExtras.id("justdirethings_item_id"), ItemIdComponent::new);

    @Override
    public Codec<Item> codec() {
        return BuiltInRegistries.ITEM.byNameCodec();
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.of(Item.class).or(TypeInfo.STRING);
    }

    @Override
    public Item wrap(RecipeScriptContext cx, Object from) {
        Item item = switch (from) {
            case null -> Items.AIR;
            case Item i -> i;
            case ItemStack stack -> stack.getItem();
            case ItemLike like -> like.asItem();
            case JsonPrimitive json -> BuiltInRegistries.ITEM.get(ResourceLocation.parse(json.getAsString()));
            default -> BuiltInRegistries.ITEM.get(ResourceLocation.parse(String.valueOf(from).trim()));
        };

        if (item == Items.AIR) {
            throw new IllegalArgumentException("Unknown item '" + from + "'");
        }

        return item;
    }

    @Override
    public boolean matches(RecipeMatchContext cx, Item value, ReplacementMatchInfo match) {
        return match.match() instanceof ItemMatch m && m.matches(cx, new ItemStack(value), match.exact());
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, Item value) {
        builder.append(BuiltInRegistries.ITEM.getKey(value));
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
