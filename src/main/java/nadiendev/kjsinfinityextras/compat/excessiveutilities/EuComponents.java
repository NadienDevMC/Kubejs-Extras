package nadiendev.kjsinfinityextras.compat.excessiveutilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Locale;

public final class EuComponents {
    private EuComponents() {
    }

    public record ChoiceComponent(RecipeComponentType<?> type, List<String> values) implements RecipeComponent<String> {
        @Override
        public Codec<String> codec() {
            return Codec.STRING.validate(s -> values.contains(s) ? DataResult.success(s) : DataResult.error(() -> "'" + s + "' is not one of " + values));
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.STRING;
        }

        @Override
        public String wrap(RecipeScriptContext cx, Object from) {
            String s = String.valueOf(from).trim().toLowerCase(Locale.ROOT);

            if (!values.contains(s)) {
                throw new IllegalArgumentException("'" + from + "' is not one of " + values);
            }

            return s;
        }

        @Override
        public boolean isEmpty(String value) {
            return value == null || value.isEmpty();
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    public record BlockOrTagComponent(RecipeComponentType<?> type) implements RecipeComponent<String> {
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
            String s = String.valueOf(from).trim();

            if (s.startsWith("#")) {
                s = s.substring(1);
            }

            return ResourceLocation.parse(s).toString();
        }

        @Override
        public boolean isEmpty(String value) {
            return value == null || value.isEmpty();
        }

        @Override
        public void buildUniqueId(UniqueIdBuilder builder, String value) {
            builder.append(ResourceLocation.parse(value));
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    public static final RecipeComponentType<String> SINGLE_ITEM_GENERATOR = RecipeComponentType.unit(KubeJSInfinityExtras.id("excessive_utilities_single_item_generator"),
        type -> new ChoiceComponent(type, List.of("ender", "explosive", "pink", "nether_star", "frosty", "halitosis", "death")));

    public static final RecipeComponentType<String> ITEM_AND_FLUID_GENERATOR = RecipeComponentType.unit(KubeJSInfinityExtras.id("excessive_utilities_item_and_fluid_generator"),
        type -> new ChoiceComponent(type, List.of("slimy", "heated_redstone")));

    public static final RecipeComponentType<String> STABILITY = RecipeComponentType.unit(KubeJSInfinityExtras.id("excessive_utilities_stability"),
        type -> new ChoiceComponent(type, List.of("either", "stable", "unstable")));

    public static final RecipeComponentType<String> INVERSION = RecipeComponentType.unit(KubeJSInfinityExtras.id("excessive_utilities_inversion"),
        type -> new ChoiceComponent(type, List.of("either", "inverted", "uninverted")));

    public static final RecipeComponentType<String> BLOCK_OR_TAG = RecipeComponentType.unit(KubeJSInfinityExtras.id("excessive_utilities_block_or_tag"), BlockOrTagComponent::new);

    static void register(RecipeComponentTypeRegistry registry) {
        registry.register(SINGLE_ITEM_GENERATOR);
        registry.register(ITEM_AND_FLUID_GENERATOR);
        registry.register(STABILITY);
        registry.register(INVERSION);
        registry.register(BLOCK_OR_TAG);
    }
}
