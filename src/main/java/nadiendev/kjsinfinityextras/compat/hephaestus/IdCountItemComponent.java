package nadiendev.kjsinfinityextras.compat.hephaestus;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentValue;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentWithParent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record IdCountItemComponent(String countKey) implements RecipeComponentWithParent<ItemStack> {
    private static final Codec<ItemStack> ID_CODEC = ResourceLocation.CODEC.xmap(
        id -> new ItemStack(BuiltInRegistries.ITEM.get(id)),
        stack -> BuiltInRegistries.ITEM.getKey(stack.getItem())
    );

    @Override
    public RecipeComponent<ItemStack> parentComponent() {
        return ItemStackComponent.ITEM_STACK.instance();
    }

    @Override
    public RecipeComponentType<?> type() {
        return ItemStackComponent.ITEM_STACK;
    }

    @Override
    public Codec<ItemStack> codec() {
        return ID_CODEC;
    }

    @Override
    public void writeToJson(KubeRecipe recipe, RecipeComponentValue<ItemStack> value, JsonObject json) {
        ItemStack stack = value.value;
        json.addProperty(value.key.name, BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());

        if (stack.getCount() > 1) {
            json.addProperty(countKey, stack.getCount());
        } else {
            json.remove(countKey);
        }
    }

    @Override
    public void readFromJson(KubeRecipe recipe, RecipeComponentValue<ItemStack> value, JsonObject json) {
        JsonElement id = json.get(value.key.name);

        if (id != null && id.isJsonPrimitive()) {
            ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id.getAsString())));
            JsonElement count = json.get(countKey);

            if (count != null && count.isJsonPrimitive()) {
                stack.setCount(count.getAsInt());
            }

            value.value = stack;
        }
    }

    @Override
    public String toString() {
        return "hephaestus_id_count_item";
    }
}
