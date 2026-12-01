package nadiendev.kjsinfinityextras.compat.justdynathings;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record BlockOrTagComponent(RecipeComponentType<?> type) implements RecipeComponent<String> {
    public static final RecipeComponentType<String> TYPE = RecipeComponentType.unit(KubeJSInfinityExtras.id("justdynathings_block_or_tag"), BlockOrTagComponent::new);

    @Override
    public Codec<String> codec() {
        return Codec.STRING;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.STRING;
    }

    @Override
    public String wrap(RecipeScriptContext cx, Object from) {
        String value = switch (from) {
            case Block block -> BuiltInRegistries.BLOCK.getKey(block).toString();
            case BlockState state -> BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
            case TagKey<?> tag -> "#" + tag.location();
            case JsonPrimitive json -> json.getAsString().trim();
            case null -> "";
            default -> String.valueOf(from).trim();
        };

        boolean tag = value.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(tag ? value.substring(1) : value);

        if (id == null) {
            throw new IllegalArgumentException("Invalid block or block tag '" + from + "'");
        }

        return tag ? "#" + id : id.toString();
    }

    @Override
    public boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, String value) {
        builder.append(ResourceLocation.parse(value.startsWith("#") ? value.substring(1) : value));
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
