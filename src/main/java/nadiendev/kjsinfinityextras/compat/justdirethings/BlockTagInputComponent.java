package nadiendev.kjsinfinityextras.compat.justdirethings;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public record BlockTagInputComponent(RecipeComponentType<?> type) implements RecipeComponent<TagKey<Block>> {
    public static final RecipeComponentType<TagKey<Block>> TYPE = RecipeComponentType.unit(KubeJSInfinityExtras.id("justdirethings_block_tag_input"), BlockTagInputComponent::new);

    private static final Codec<TagKey<Block>> CODEC = TagKey.codec(Registries.BLOCK).fieldOf("tag").codec();

    @Override
    public Codec<TagKey<Block>> codec() {
        return CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TypeInfo.STRING;
    }

    @Override
    @SuppressWarnings("unchecked")
    public TagKey<Block> wrap(RecipeScriptContext cx, Object from) {
        if (from instanceof TagKey<?> tag) {
            return (TagKey<Block>) tag;
        }

        String id = from instanceof JsonPrimitive json ? json.getAsString() : String.valueOf(from).trim();

        if (id.startsWith("#")) {
            id = id.substring(1);
        }

        return TagKey.create(Registries.BLOCK, ResourceLocation.parse(id));
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, TagKey<Block> value) {
        builder.append(value.location());
    }

    @Override
    public String toString() {
        return type.toString();
    }
}
