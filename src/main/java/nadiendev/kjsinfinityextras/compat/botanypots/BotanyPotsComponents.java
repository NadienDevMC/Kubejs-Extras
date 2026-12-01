package nadiendev.kjsinfinityextras.compat.botanypots;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.BlockWrapper;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.rhino.Wrapper;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.darkhax.botanypots.common.api.data.SoundEffect;
import net.darkhax.botanypots.common.api.data.display.types.Display;
import net.darkhax.botanypots.common.api.data.display.types.DisplayType;
import net.darkhax.botanypots.common.api.data.growthamount.GrowthAmount;
import net.darkhax.botanypots.common.api.data.growthamount.GrowthAmountType;
import net.darkhax.botanypots.common.api.data.itemdrops.ItemDropProvider;
import net.darkhax.botanypots.common.api.data.itemdrops.ItemDropProviderType;
import net.darkhax.botanypots.common.impl.data.display.types.AgingDisplayState;
import net.darkhax.botanypots.common.impl.data.display.types.BasicOptions;
import net.darkhax.botanypots.common.impl.data.display.types.SimpleDisplayState;
import net.darkhax.botanypots.common.impl.data.growthamount.ConstantGrowthAmount;
import net.darkhax.botanypots.common.impl.data.growthamount.PercentageGrowthAmount;
import net.darkhax.botanypots.common.impl.data.growthamount.RangedGrowthAmount;
import net.darkhax.botanypots.common.impl.data.itemdrops.SimpleDropProvider;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class BotanyPotsComponents {
    private BotanyPotsComponents() {
    }

    public static final RecipeComponentType<Display> DISPLAY = RecipeComponentType.unit(KubeJSInfinityExtras.id("botanypots_display"), type -> new DisplayComponent(type, false));
    public static final RecipeComponentType<Display> CROP_DISPLAY = RecipeComponentType.unit(KubeJSInfinityExtras.id("botanypots_crop_display"), type -> new DisplayComponent(type, true));
    public static final RecipeComponentType<ItemDropProvider> DROP = RecipeComponentType.unit(KubeJSInfinityExtras.id("botanypots_drop"), DropComponent::new);
    public static final RecipeComponentType<GrowthAmount> GROWTH = RecipeComponentType.unit(KubeJSInfinityExtras.id("botanypots_growth"), GrowthComponent::new);
    public static final RecipeComponentType<SoundEffect> SOUND = RecipeComponentType.unit(KubeJSInfinityExtras.id("botanypots_sound"), SoundComponent::new);
    public static final RecipeComponentType<BlockPredicate> BLOCK_PREDICATE = RecipeComponentType.unit(KubeJSInfinityExtras.id("botanypots_block_predicate"), BlockPredicateComponent::new);
    public static final RecipeComponentType<BasicOptions> RENDER_OPTIONS = RecipeComponentType.unit(KubeJSInfinityExtras.id("botanypots_render_options"), RenderOptionsComponent::new);

    public static final List<RecipeComponentType<?>> ALL = List.of(DISPLAY, CROP_DISPLAY, DROP, GROWTH, SOUND, BLOCK_PREDICATE, RENDER_OPTIONS);

    static Object unwrap(Object from) {
        return from instanceof Wrapper ? Wrapper.unwrapped(from) : from;
    }

    static <T> T parse(RecipeScriptContext cx, Codec<T> codec, Object from) {
        JsonElement json = from instanceof JsonElement e ? e : JsonUtils.of(cx.cx(), from);
        return codec.parse(cx.ops().json(), json).getOrThrow();
    }

    static boolean isText(Object from) {
        return from instanceof CharSequence || from instanceof JsonPrimitive p && p.isString();
    }

    static String text(Object from) {
        return from instanceof JsonPrimitive p ? p.getAsString() : from.toString();
    }

    private abstract static class Base<T> implements RecipeComponent<T> {
        private final RecipeComponentType<?> type;
        private final Codec<T> codec;
        private final Class<T> clazz;

        Base(RecipeComponentType<?> type, Codec<T> codec, Class<T> clazz) {
            this.type = type;
            this.codec = codec;
            this.clazz = clazz;
        }

        @Override
        public RecipeComponentType<?> type() {
            return type;
        }

        @Override
        public Codec<T> codec() {
            return codec;
        }

        @Override
        public TypeInfo typeInfo() {
            return TypeInfo.of(clazz).or(TypeInfo.STRING).or(TypeInfo.RAW_MAP);
        }

        @Override
        public String toString() {
            return type.toString();
        }
    }

    public static final class DisplayComponent extends Base<Display> {
        private final boolean crop;

        DisplayComponent(RecipeComponentType<?> type, boolean crop) {
            super(type, DisplayType.DISPLAY_STATE_CODEC, Display.class);
            this.crop = crop;
        }

        @Override
        public Display wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);

            return switch (from) {
                case Display display -> display;
                case BlockState state -> new SimpleDisplayState(state, BasicOptions.ofDefault());
                case Block block -> fromBlock(block);
                case null -> throw new IllegalArgumentException("Display can't be null");
                default -> {
                    if (isText(from)) {
                        String s = text(from);
                        BlockState state = BlockWrapper.parseBlockState(cx.registries(), s);
                        yield s.indexOf('[') < 0 ? fromBlock(state.getBlock()) : new SimpleDisplayState(state, BasicOptions.ofDefault());
                    }

                    yield parse(cx, codec(), from);
                }
            };
        }

        private Display fromBlock(Block block) {
            if (crop) {
                boolean aging = block.getStateDefinition().getProperties().stream()
                    .anyMatch(p -> p instanceof IntegerProperty && p.getName().equals("age"));

                if (aging) {
                    return new AgingDisplayState(block, BasicOptions.ofDefault());
                }
            }

            return new SimpleDisplayState(block.defaultBlockState(), BasicOptions.ofDefault());
        }
    }

    public static final class DropComponent extends Base<ItemDropProvider> {
        DropComponent(RecipeComponentType<?> type) {
            super(type, ItemDropProviderType.DROP_PROVIDER_CODEC, ItemDropProvider.class);
        }

        @Override
        public ItemDropProvider wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);

            if (from instanceof ItemDropProvider provider) {
                return provider;
            }

            if (from instanceof JsonObject json && json.has("type") || from instanceof Map<?, ?> map && map.containsKey("type")) {
                return parse(cx, codec(), from);
            }

            if (from instanceof Map<?, ?> map && (map.containsKey("item") || map.containsKey("result"))) {
                Object item = map.containsKey("item") ? map.get("item") : map.get("result");
                Object chance = map.get("chance");
                return simple(ItemStackComponent.ITEM_STACK.instance().wrap(cx, item), chance instanceof Number n ? n.floatValue() : 1F);
            }

            return simple(ItemStackComponent.ITEM_STACK.instance().wrap(cx, from), 1F);
        }

        static ItemDropProvider simple(ItemStack stack, float chance) {
            return new SimpleDropProvider(List.of(new SimpleDropProvider.SimpleDrop(stack, Math.clamp(chance, 0F, 1F))));
        }
    }

    public static final class GrowthComponent extends Base<GrowthAmount> {
        GrowthComponent(RecipeComponentType<?> type) {
            super(type, GrowthAmountType.GROWTH_AMOUNT_CODEC, GrowthAmount.class);
        }

        @Override
        public TypeInfo typeInfo() {
            return super.typeInfo().or(TypeInfo.NUMBER).or(TypeInfo.RAW_LIST);
        }

        @Override
        public GrowthAmount wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);

            if (from instanceof GrowthAmount amount) {
                return amount;
            }

            if (from instanceof JsonPrimitive p && p.isNumber()) {
                from = p.getAsNumber();
            }

            if (from instanceof Number n) {
                double d = n.doubleValue();
                return d == Math.rint(d) && d >= 1 ? new ConstantGrowthAmount((int) d) : new PercentageGrowthAmount((float) d);
            }

            if (from instanceof List<?> list && list.size() == 2 && list.get(0) instanceof Number min && list.get(1) instanceof Number max) {
                return new RangedGrowthAmount(min.intValue(), max.intValue());
            }

            if (from instanceof Map<?, ?> map && !map.containsKey("type") && map.get("min") instanceof Number min && map.get("max") instanceof Number max) {
                return new RangedGrowthAmount(min.intValue(), max.intValue());
            }

            return parse(cx, codec(), from);
        }
    }

    public static final class SoundComponent extends Base<SoundEffect> {
        SoundComponent(RecipeComponentType<?> type) {
            super(type, SoundEffect.CODEC.codec(), SoundEffect.class);
        }

        @Override
        public SoundEffect wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);

            if (from instanceof SoundEffect effect) {
                return effect;
            }

            if (isText(from)) {
                ResourceLocation id = ResourceLocation.parse(text(from));
                Holder<SoundEvent> holder = BuiltInRegistries.SOUND_EVENT.getHolder(id)
                    .<Holder<SoundEvent>>map(h -> h)
                    .orElseGet(() -> Holder.direct(SoundEvent.createVariableRangeEvent(id)));
                return new SoundEffect(holder, SoundSource.BLOCKS, 1F, 1F);
            }

            if (from instanceof Map<?, ?> map && map.get("category") instanceof CharSequence category) {
                JsonObject json = JsonUtils.of(cx.cx(), from).getAsJsonObject();
                json.addProperty("category", category.toString().toUpperCase(Locale.ROOT));
                return parse(cx, codec(), json);
            }

            return parse(cx, codec(), from);
        }
    }

    public static final class BlockPredicateComponent extends Base<BlockPredicate> {
        BlockPredicateComponent(RecipeComponentType<?> type) {
            super(type, BlockPredicate.CODEC, BlockPredicate.class);
        }

        @Override
        public BlockPredicate wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);

            return switch (from) {
                case BlockPredicate predicate -> predicate;
                case Block block -> BlockPredicate.Builder.block().of(block).build();
                case null -> throw new IllegalArgumentException("Block predicate can't be null");
                default -> {
                    if (isText(from)) {
                        String s = text(from);

                        if (s.startsWith("#")) {
                            yield BlockPredicate.Builder.block().of(TagKey.create(Registries.BLOCK, ResourceLocation.parse(s.substring(1)))).build();
                        }

                        yield BlockPredicate.Builder.block().of(BlockWrapper.parseBlockState(cx.registries(), s).getBlock()).build();
                    }

                    yield parse(cx, codec(), from);
                }
            };
        }
    }

    public static final class RenderOptionsComponent extends Base<BasicOptions> {
        RenderOptionsComponent(RecipeComponentType<?> type) {
            super(type, BasicOptions.CODEC, BasicOptions.class);
        }

        @Override
        public BasicOptions wrap(RecipeScriptContext cx, Object from) {
            from = unwrap(from);
            return from instanceof BasicOptions options ? options : parse(cx, codec(), from);
        }
    }
}
