package nadiendev.kjsinfinityextras.compat.twilightforest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.IgnoreComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.recipe.match.ItemMatch;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.function.RecipeFunctionInstance;
import dev.latvian.mods.kubejs.recipe.schema.function.ResolvedRecipeSchemaFunction;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class TfComponents {
    private TfComponents() {
    }

    public record ItemIdComponent(RecipeComponentType<?> type) implements RecipeComponent<Item> {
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
                default -> BuiltInRegistries.ITEM.get(ResourceLocation.parse(String.valueOf(from)));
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

    public record ComponentMapComponent(RecipeComponentType<?> type) implements RecipeComponent<JsonObject> {
        private static final Codec<JsonObject> CODEC = ExtraCodecs.JSON.comapFlatMap(
            json -> json.isJsonObject() ? DataResult.success(json.getAsJsonObject()) : DataResult.error(() -> "Expected a JSON object, got " + json),
            Function.identity()
        );

        @Override
        public Codec<JsonObject> codec() {
            return CODEC;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.of(Map.class);
        }

        @Override
        public JsonObject wrap(RecipeScriptContext cx, Object from) {
            JsonElement json = from instanceof JsonElement e ? e : JsonUtils.of(cx.cx(), from);

            if (json == null || json.isJsonNull()) {
                return new JsonObject();
            }

            if (!json.isJsonObject()) {
                throw new IllegalArgumentException("Expected a data component map object, got " + from);
            }

            return json.getAsJsonObject().deepCopy();
        }

        @Override
        public boolean allowEmpty() {
            return true;
        }

        @Override
        public boolean isEmpty(JsonObject value) {
            return value == null || value.isEmpty();
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    public static final RecipeComponentType<Item> ITEM_ID = RecipeComponentType.unit(KubeJSInfinityExtras.id("twilightforest_item_id"), ItemIdComponent::new);
    public static final RecipeComponentType<JsonObject> COMPONENT_MAP = RecipeComponentType.unit(KubeJSInfinityExtras.id("twilightforest_component_map"), ComponentMapComponent::new);

    static void register(RecipeComponentTypeRegistry registry) {
        registry.register(ITEM_ID);
        registry.register(COMPONENT_MAP);
    }

    public record PutComponentFunction(String name, RecipeKey<JsonObject> key) implements ResolvedRecipeSchemaFunction {
        private static final List<RecipeComponent<?>> ARGUMENTS = List.of(IgnoreComponent.INSTANCE, IgnoreComponent.INSTANCE);

        public static RecipeSchema add(RecipeSchema schema, String name, RecipeKey<JsonObject> key) {
            return schema.function(new RecipeFunctionInstance(name, ARGUMENTS, new PutComponentFunction(name, key)));
        }

        @Override
        public List<RecipeComponent<?>> arguments() {
            return ARGUMENTS;
        }

        @Override
        public void execute(RecipeScriptContext cx, List<Object> args) {
            KubeRecipe recipe = cx.recipe();

            try {
                if (args.isEmpty() || args.getFirst() == null) {
                    throw new IllegalArgumentException("missing data component type");
                }

                String type = ResourceLocation.parse(String.valueOf(args.getFirst())).toString();

                if (!BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.parse(type))) {
                    throw new IllegalArgumentException("unknown data component type '" + type + "'");
                }

                Object raw = args.size() > 1 ? args.get(1) : null;
                JsonElement value = raw == null ? new JsonObject() : raw instanceof JsonElement e ? e : JsonUtils.of(cx.cx(), raw);
                JsonObject current = recipe.getValue(key);
                JsonObject map = current == null ? new JsonObject() : current.deepCopy();
                map.add(type, value);
                recipe.setValue(key, map);
            } catch (Exception ex) {
                ConsoleJS.SERVER.error("." + name + "(" + args + ") failed on " + recipe.type.id + " recipe: " + ex.getMessage());
            }
        }
    }
}
