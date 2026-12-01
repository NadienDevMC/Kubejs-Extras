package nadiendev.kjsinfinityextras.compat.xycraft;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.BlockWrapper;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.FluidStackComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.component.SizedFluidIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.SizedIngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.Wrapper;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import tv.soaryn.xycraft.core.utils.rules.IRule;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public final class XyComponents {
    private XyComponents() {
    }

    static final String CORE = "xycraft_core";

    private static Object unwrap(Object from) {
        while (from instanceof Wrapper w) {
            from = w.unwrap();
        }

        return from;
    }

    private static String text(Object o) {
        o = unwrap(o);
        return o instanceof JsonElement json && json.isJsonPrimitive() ? json.getAsString() : String.valueOf(o).trim();
    }

    private static Map<String, Object> mapOf(RecipeScriptContext cx, Object from) {
        if (from == null || from instanceof CharSequence || from instanceof Number || from instanceof Boolean) {
            return null;
        }

        try {
            return cx.cx().optionalMapOf(from);
        } catch (Exception ex) {
            return null;
        }
    }

    private static void error(String message) {
        ConsoleJS.SERVER.error("[KubeJS Infinity Extras / XyCraft] " + message);
    }

    public record RuleComponent(RecipeComponentType<?> type) implements RecipeComponent<JsonObject> {
        private static final Codec<JsonObject> CODEC = ExtraCodecs.JSON.comapFlatMap(
            json -> json.isJsonObject() ? DataResult.success(json.getAsJsonObject()) : DataResult.error(() -> "Expected a rule object, got " + json),
            Function.identity()
        );

        @Override
        public Codec<JsonObject> codec() {
            return CODEC;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.NONE;
        }

        @Override
        public JsonObject wrap(RecipeScriptContext cx, Object from) {
            JsonObject rule = toRule(cx, from);
            validateRule(rule, from);
            return rule;
        }

        @Override
        public boolean isEmpty(JsonObject value) {
            return value == null || value.isEmpty();
        }

        @Override
        public void buildUniqueId(UniqueIdBuilder builder, JsonObject value) {
            for (String key : List.of("block", "fluid_type", "tag")) {
                if (value.has(key) && value.get(key).isJsonPrimitive()) {
                    ResourceLocation id = ResourceLocation.tryParse(value.get(key).getAsString());

                    if (id != null) {
                        builder.append(id);
                        return;
                    }
                }
            }
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    static JsonObject rule(String type) {
        JsonObject json = new JsonObject();
        json.addProperty("predicate_type", CORE + ":" + type);
        return json;
    }

    static JsonObject stateRule(RecipeScriptContext cx, String state) {
        JsonObject json = rule("block_state_rule");

        try {
            BlockState parsed = BlockWrapper.parseBlockState(cx.registries(), state);
            json.add("block_state", BlockState.CODEC.encodeStart(JsonOps.INSTANCE, parsed).getOrThrow());
        } catch (Exception ex) {
            error("Invalid block state '" + state + "': " + ex.getMessage());
        }

        return json;
    }

    static JsonObject propertyRule(String name, String value) {
        JsonObject json = rule("property_rule");
        json.addProperty("property", name);
        json.addProperty("value", value);
        return json;
    }

    static JsonObject fluidRule(String s) {
        if (s.startsWith("#")) {
            JsonObject json = rule("fluid_tag_rule");
            json.addProperty("tag", s.substring(1));
            return json;
        }

        JsonObject json = rule("fluid_type_rule");
        json.addProperty("fluid_type", s);
        return json;
    }

    static JsonObject blockRule(String s) {
        if (s.startsWith("#")) {
            JsonObject json = rule("block_tag_rule");
            json.addProperty("tag", s.substring(1));
            return json;
        }

        int bracket = s.indexOf('[');

        if (bracket > 0 && s.endsWith("]")) {
            JsonObject json = rule("fuzzy_block_state_rule");
            json.addProperty("block", s.substring(0, bracket).trim());
            JsonObject properties = new JsonObject();

            for (String pair : s.substring(bracket + 1, s.length() - 1).split(",")) {
                int eq = pair.indexOf('=');

                if (eq > 0) {
                    properties.addProperty(pair.substring(0, eq).trim(), pair.substring(eq + 1).trim());
                }
            }

            if (!properties.isEmpty()) {
                json.add("properties", properties);
            }

            return json;
        }

        JsonObject json = rule("block_rule");
        json.addProperty("block", s);
        return json;
    }

    static JsonObject toRule(RecipeScriptContext cx, Object from) {
        from = unwrap(from);

        if (from instanceof JsonObject json) {
            return json.deepCopy();
        }

        if (from instanceof CharSequence || from instanceof JsonElement) {
            return blockRule(text(from));
        }

        Map<String, Object> map = mapOf(cx, from);

        if (map == null) {
            error("Can not read an XyCraft rule from " + from);
            return new JsonObject();
        }

        if (map.containsKey("predicate_type")) {
            JsonObject json = new JsonObject();

            for (Map.Entry<String, Object> entry : map.entrySet()) {
                Map<String, Object> nested = mapOf(cx, unwrap(entry.getValue()));

                if (nested != null) {
                    JsonObject obj = new JsonObject();
                    nested.forEach((k, v) -> obj.addProperty(k, text(v)));
                    json.add(entry.getKey(), obj);
                } else {
                    json.addProperty(entry.getKey(), text(entry.getValue()));
                }
            }

            String type = json.get("predicate_type").getAsString();

            if (!type.contains(":")) {
                json.addProperty("predicate_type", CORE + ":" + type);
            }

            return json;
        }

        if (map.containsKey("fluid")) {
            return fluidRule(text(map.get("fluid")));
        }

        if (map.containsKey("fluid_tag")) {
            String tag = text(map.get("fluid_tag"));
            return fluidRule(tag.startsWith("#") ? tag : "#" + tag);
        }

        if (map.containsKey("block_state")) {
            return stateRule(cx, text(map.get("block_state")));
        }

        if (map.containsKey("property")) {
            return propertyRule(text(map.get("property")), text(map.get("value")));
        }

        if (map.containsKey("tag")) {
            String tag = text(map.get("tag"));
            return blockRule(tag.startsWith("#") ? tag : "#" + tag);
        }

        if (map.containsKey("block")) {
            Map<String, Object> properties = mapOf(cx, unwrap(map.get("properties")));

            if (properties == null || properties.isEmpty()) {
                return blockRule(text(map.get("block")));
            }

            JsonObject json = rule("fuzzy_block_state_rule");
            json.addProperty("block", text(map.get("block")));
            JsonObject props = new JsonObject();
            properties.forEach((k, v) -> props.addProperty(k, text(v)));
            json.add("properties", props);
            return json;
        }

        error("Can not read an XyCraft rule from " + from + " (expected block id, #tag, {fluid: ...}, {block_state: ...}, {property, value} or a rule object)");
        return new JsonObject();
    }

    static void validateRule(JsonObject rule, Object source) {
        if (rule.isEmpty()) {
            return;
        }

        try {
            IRule.RULE_CODEC.parse(JsonOps.INSTANCE, rule).ifError(e -> error("Invalid XyCraft rule " + source + " -> " + rule + ": " + e.message()));
        } catch (Exception ex) {
            error("Invalid XyCraft rule " + source + " -> " + rule + ": " + ex.getMessage());
        }
    }

    public record ContentObjectComponent(RecipeComponentType<?> type) implements RecipeComponent<Either<FluidStack, ItemStack>> {
        private static final Codec<Either<FluidStack, ItemStack>> CODEC = Codec.either(FluidStack.OPTIONAL_CODEC, ItemStack.OPTIONAL_CODEC);

        @Override
        public Codec<Either<FluidStack, ItemStack>> codec() {
            return CODEC;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.NONE;
        }

        @Override
        public Either<FluidStack, ItemStack> wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);

            try {
                if (from instanceof FluidStack || from instanceof Fluid || from instanceof SizedFluidIngredient || from instanceof FluidIngredient) {
                    return Either.left(FluidStackComponent.FLUID_STACK.instance().wrap(cx, from));
                }

                Map<String, Object> map = mapOf(cx, from);

                if (map != null && (map.containsKey("fluid") || map.containsKey("amount"))) {
                    String id = text(map.containsKey("fluid") ? map.get("fluid") : map.get("id"));
                    int amount = map.get("amount") instanceof Number n ? n.intValue() : FluidType.BUCKET_VOLUME;
                    Fluid fluid = BuiltInRegistries.FLUID.getOptional(ResourceLocation.parse(id)).orElse(null);

                    if (fluid == null) {
                        error("Unknown fluid '" + id + "'");
                        return Either.left(FluidStack.EMPTY);
                    }

                    return Either.left(new FluidStack(fluid, amount));
                }

                ItemStack stack = null;

                try {
                    stack = ItemStackComponent.ITEM_STACK.instance().wrap(cx, from);
                } catch (Exception ignored) {
                }

                if ((stack == null || stack.isEmpty()) && from instanceof CharSequence) {
                    FluidStack fluid = FluidStackComponent.FLUID_STACK.instance().wrap(cx, from);

                    if (!fluid.isEmpty()) {
                        return Either.left(fluid);
                    }
                }

                if (stack == null || stack.isEmpty()) {
                    error("Can not read an item or fluid output from " + from);
                    return Either.right(ItemStack.EMPTY);
                }

                return Either.right(stack);
            } catch (Exception ex) {
                error("Can not read an item or fluid output from " + from + ": " + ex.getMessage());
                return Either.right(ItemStack.EMPTY);
            }
        }

        @Override
        public boolean isEmpty(Either<FluidStack, ItemStack> value) {
            return value == null || value.map(FluidStack::isEmpty, ItemStack::isEmpty);
        }

        @Override
        public void buildUniqueId(UniqueIdBuilder builder, Either<FluidStack, ItemStack> value) {
            value.ifLeft(f -> {
                if (!f.isEmpty()) {
                    builder.append(BuiltInRegistries.FLUID.getKey(f.getFluid()));
                }
            }).ifRight(i -> {
                if (!i.isEmpty()) {
                    builder.append(BuiltInRegistries.ITEM.getKey(i.getItem()));
                }
            });
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    public record ContentIngredientComponent(RecipeComponentType<?> type) implements RecipeComponent<Either<SizedFluidIngredient, SizedIngredient>> {
        private static final Codec<Either<SizedFluidIngredient, SizedIngredient>> CODEC = Codec.either(SizedFluidIngredient.FLAT_CODEC, SizedIngredient.FLAT_CODEC);

        @Override
        public Codec<Either<SizedFluidIngredient, SizedIngredient>> codec() {
            return CODEC;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.NONE;
        }

        @Override
        public Either<SizedFluidIngredient, SizedIngredient> wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);

            try {
                if (from instanceof FluidStack || from instanceof Fluid || from instanceof SizedFluidIngredient || from instanceof FluidIngredient) {
                    return Either.left(SizedFluidIngredientComponent.FLAT.instance().wrap(cx, from));
                }

                Map<String, Object> map = mapOf(cx, from);

                if (map != null && (map.containsKey("fluid") || map.containsKey("fluid_tag") || map.containsKey("amount"))) {
                    return Either.left(fluidIngredient(map));
                }

                SizedIngredient item = null;

                try {
                    item = SizedIngredientComponent.FLAT.instance().wrap(cx, from);
                } catch (Exception ignored) {
                }

                if ((item == null || item.ingredient().isEmpty()) && from instanceof CharSequence) {
                    SizedFluidIngredient fluid = SizedFluidIngredientComponent.FLAT.instance().wrap(cx, from);

                    if (!fluid.ingredient().isEmpty()) {
                        return Either.left(fluid);
                    }
                }

                if (item == null || item.ingredient().isEmpty()) {
                    error("Can not read an item or fluid ingredient from " + from);
                    return Either.right(new SizedIngredient(Ingredient.EMPTY, 1));
                }

                return Either.right(itemSafe(item));
            } catch (Exception ex) {
                error("Can not read an item or fluid ingredient from " + from + ": " + ex.getMessage());
                return Either.right(new SizedIngredient(Ingredient.EMPTY, 1));
            }
        }

        @Override
        public boolean isEmpty(Either<SizedFluidIngredient, SizedIngredient> value) {
            return value == null || value.map(f -> f.amount() <= 0 || f.ingredient().isEmpty(), i -> i.count() <= 0 || i.ingredient().isEmpty());
        }

        @Override
        public void buildUniqueId(UniqueIdBuilder builder, Either<SizedFluidIngredient, SizedIngredient> value) {
            value.ifLeft(f -> SizedFluidIngredientComponent.FLAT.instance().buildUniqueId(builder, f))
                .ifRight(i -> {
                    ItemStack[] items = i.ingredient().getItems();

                    if (items.length > 0) {
                        builder.append(BuiltInRegistries.ITEM.getKey(items[0].getItem()));
                    }
                });
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    static SizedFluidIngredient fluidIngredient(Map<String, Object> map) {
        JsonObject json = new JsonObject();
        String fluid = map.containsKey("fluid") ? text(map.get("fluid")) : null;
        String tag = map.containsKey("fluid_tag") ? text(map.get("fluid_tag")) : map.containsKey("tag") ? text(map.get("tag")) : null;

        if (fluid != null && fluid.startsWith("#")) {
            tag = fluid.substring(1);
            fluid = null;
        }

        if (tag != null && tag.startsWith("#")) {
            tag = tag.substring(1);
        }

        if (fluid != null) {
            json.addProperty("fluid", fluid);
        } else if (tag != null) {
            json.addProperty("tag", tag);
        }

        json.addProperty("amount", map.get("amount") instanceof Number n ? n.intValue() : FluidType.BUCKET_VOLUME);
        return SizedFluidIngredient.FLAT_CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
    }

    static SizedIngredient itemSafe(SizedIngredient sized) {
        Ingredient in = sized.ingredient();

        if (in.isCustom() || in.isEmpty()) {
            return sized;
        }

        Ingredient.Value[] values = in.getValues();

        if (values.length == 1 && values[0] instanceof Ingredient.ItemValue) {
            return sized;
        }

        HolderSet<Item> set;

        if (values.length == 1 && values[0] instanceof Ingredient.TagValue(TagKey<Item> tag)) {
            set = BuiltInRegistries.ITEM.getOrCreateTag(tag);
        } else {
            LinkedHashSet<Holder<Item>> holders = new LinkedHashSet<>();

            for (ItemStack stack : in.getItems()) {
                holders.add(stack.getItemHolder());
            }

            set = HolderSet.direct(new ArrayList<>(holders));
        }

        return new SizedIngredient(DataComponentIngredient.of(false, DataComponentPredicate.EMPTY, set), sized.count());
    }

    public record ChanceOutput(ItemStack result, int chance) {
        public static final Codec<ChanceOutput> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.CODEC.fieldOf("result").forGetter(ChanceOutput::result),
            Codec.BYTE.xmap(b -> (int) b, n -> (byte) (int) n).fieldOf("chance").forGetter(ChanceOutput::chance)
        ).apply(i, ChanceOutput::new));

        public static ChanceOutput of(ItemStack result, Number chance) {
            int c = chance == null ? 100 : (int) Math.round(chance.doubleValue());
            return new ChanceOutput(result, Math.max(1, Math.min(100, c)));
        }
    }

    public record ChanceOutputComponent(RecipeComponentType<?> type) implements RecipeComponent<ChanceOutput> {
        @Override
        public Codec<ChanceOutput> codec() {
            return ChanceOutput.CODEC;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.NONE;
        }

        @Override
        public ChanceOutput wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);

            if (from instanceof ChanceOutput output) {
                return output;
            }

            try {
                Map<String, Object> map = mapOf(cx, from);

                if (map != null && map.containsKey("chance")) {
                    Object item = map.containsKey("item") ? map.get("item") : map.get("result");
                    Number chance = unwrap(map.get("chance")) instanceof Number n ? n : 100;
                    return ChanceOutput.of(ItemStackComponent.ITEM_STACK.instance().wrap(cx, unwrap(item)), chance);
                }

                return ChanceOutput.of(ItemStackComponent.ITEM_STACK.instance().wrap(cx, from), 100);
            } catch (Exception ex) {
                error("Can not read a crusher output from " + from + ": " + ex.getMessage());
                return new ChanceOutput(ItemStack.EMPTY, 100);
            }
        }

        @Override
        public boolean isEmpty(ChanceOutput value) {
            return value == null || value.result().isEmpty();
        }

        @Override
        public void buildUniqueId(UniqueIdBuilder builder, ChanceOutput value) {
            if (!value.result().isEmpty()) {
                builder.append(BuiltInRegistries.ITEM.getKey(value.result().getItem()));
            }
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    static final List<String> DIRECTIONS = List.of("down", "up", "north", "south", "west", "east");

    public record DirectionComponent(RecipeComponentType<?> type) implements RecipeComponent<String> {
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
            String s = text(from).toLowerCase(Locale.ROOT);

            if (!DIRECTIONS.contains(s)) {
                error("'" + from + "' is not a direction " + DIRECTIONS);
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

    public record FluidTypeIdComponent(RecipeComponentType<?> type) implements RecipeComponent<String> {
        @Override
        public Codec<String> codec() {
            return Codec.STRING;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.NONE;
        }

        @Override
        public String wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);
            FluidType fluidType = from instanceof FluidStack stack ? stack.getFluidType() : from instanceof Fluid fluid ? fluid.getFluidType() : null;

            if (fluidType != null) {
                ResourceLocation id = NeoForgeRegistries.FLUID_TYPES.getKey(fluidType);
                return id == null ? "" : id.toString();
            }

            String s = text(from);
            ResourceLocation id = ResourceLocation.tryParse(s);

            if (id == null || !NeoForgeRegistries.FLUID_TYPES.containsKey(id)) {
                error("Unknown fluid type '" + s + "'");
                return s;
            }

            return id.toString();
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

    static JsonObject fluidRuleOf(RecipeScriptContext cx, Object from) {
        from = unwrap(from);

        if (from instanceof FluidStack || from instanceof Fluid) {
            return fluidRule(FLUID_TYPE_ID.instance().wrap(cx, from));
        }

        return fluidRule(text(from));
    }

    public static final RecipeComponentType<JsonObject> RULE = RecipeComponentType.unit(KubeJSInfinityExtras.id("xycraft_rule"), RuleComponent::new);
    public static final RecipeComponentType<Either<FluidStack, ItemStack>> CONTENT = RecipeComponentType.unit(KubeJSInfinityExtras.id("xycraft_content"), ContentObjectComponent::new);
    public static final RecipeComponentType<Either<SizedFluidIngredient, SizedIngredient>> CONTENT_INGREDIENT = RecipeComponentType.unit(KubeJSInfinityExtras.id("xycraft_content_ingredient"), ContentIngredientComponent::new);
    public static final RecipeComponentType<ChanceOutput> CHANCE_OUTPUT = RecipeComponentType.unit(KubeJSInfinityExtras.id("xycraft_chance_output"), ChanceOutputComponent::new);
    public static final RecipeComponentType<String> DIRECTION = RecipeComponentType.unit(KubeJSInfinityExtras.id("xycraft_direction"), DirectionComponent::new);
    public static final RecipeComponentType<String> FLUID_TYPE_ID = RecipeComponentType.unit(KubeJSInfinityExtras.id("xycraft_fluid_type"), FluidTypeIdComponent::new);

    static void register(RecipeComponentTypeRegistry registry) {
        registry.register(RULE);
        registry.register(CONTENT);
        registry.register(CONTENT_INGREDIENT);
        registry.register(CHANCE_OUTPUT);
        registry.register(DIRECTION);
        registry.register(FLUID_TYPE_ID);
    }
}
