package nadiendev.kjsinfinityextras.compat.botanypots;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.BlockComponent;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.IngredientComponent;
import dev.latvian.mods.kubejs.recipe.component.ItemStackComponent;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.function.RecipeFunctionInstance;
import dev.latvian.mods.kubejs.recipe.schema.function.ResolvedRecipeSchemaFunction;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.rhino.type.TypeInfo;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.ChainFunctions;
import net.darkhax.botanypots.common.api.data.SoundEffect;
import net.darkhax.botanypots.common.api.data.display.types.Display;
import net.darkhax.botanypots.common.api.data.growthamount.GrowthAmount;
import net.darkhax.botanypots.common.api.data.itemdrops.ItemDropProvider;
import net.darkhax.botanypots.common.impl.data.display.types.BasicOptions;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public interface BotanyPotsSchemas {
    RecipeComponent<Ingredient> INGREDIENT = IngredientComponent.INGREDIENT.instance();
    RecipeComponent<Integer> GROW_TIME_COMPONENT = NumberComponent.INT.range(1, Integer.MAX_VALUE);
    RecipeComponent<Integer> LIGHT_COMPONENT = NumberComponent.INT.range(0, 15);
    RecipeComponent<Float> POSITIVE_FLOAT = NumberComponent.FLOAT.range(0F, Float.MAX_VALUE);

    RecipeKey<Integer> LIGHT_LEVEL = LIGHT_COMPONENT.key("light_level", ComponentRole.OTHER).defaultOptional().functionNames("light_level", "light");
    RecipeKey<String> FUNCTION = StringComponent.ID.key("function", ComponentRole.OTHER).defaultOptional().functionNames("function", "harvest_function", "on_harvest");
    RecipeKey<BlockPredicate> POT_PREDICATE = BotanyPotsComponents.BLOCK_PREDICATE.key("pot_predicate", ComponentRole.OTHER).defaultOptional().functionNames("pot_predicate", "pot");
    RecipeKey<Float> YIELD = POSITIVE_FLOAT.key("yield", ComponentRole.OTHER).defaultOptional().functionNames("yield", "base_yield");
    RecipeKey<Float> YIELD_SCALE = POSITIVE_FLOAT.key("yield_scale", ComponentRole.OTHER).defaultOptional();
    RecipeKey<Integer> GROW_TIME = GROW_TIME_COMPONENT.key("grow_time", ComponentRole.OTHER).defaultOptional().functionNames("grow_time", "growth_time", "time");
    RecipeKey<Ingredient> CROP_SOIL = INGREDIENT.key("soil", ComponentRole.INPUT).defaultOptional().functionNames("soil", "soils");
    RecipeKey<List<ItemDropProvider>> DROPS = BotanyPotsComponents.DROP.instance().asListOrSelf().key("drops", ComponentRole.OUTPUT).defaultOptional().functionNames("drops");
    RecipeKey<BasicOptions> RENDER_OPTIONS = BotanyPotsComponents.RENDER_OPTIONS.key("render_options", ComponentRole.OTHER).defaultOptional().functionNames("render_options", "options");
    RecipeKey<Float> GROWTH_MODIFIER = NumberComponent.FLOAT.key("growth_modifier", ComponentRole.OTHER).defaultOptional().functionNames("growth_modifier", "growth");
    RecipeKey<Float> YIELD_MODIFIER = POSITIVE_FLOAT.key("yield_modifier", ComponentRole.OTHER).defaultOptional().functionNames("yield_modifier", "yield");
    RecipeKey<Ingredient> SOIL_ITEM = INGREDIENT.key("soil_item", ComponentRole.INPUT).defaultOptional().functionNames("soil_item", "soil");
    RecipeKey<Ingredient> SEED_ITEM = INGREDIENT.key("seed_item", ComponentRole.INPUT).defaultOptional().functionNames("seed_item", "seed", "crop");
    RecipeKey<Boolean> NOTIFY_SCULK = BooleanComponent.BOOLEAN.key("notify_sculk", ComponentRole.OTHER).defaultOptional();
    RecipeKey<SoundEffect> SOUND_EFFECT = BotanyPotsComponents.SOUND.key("sound_effect", ComponentRole.OTHER).defaultOptional().functionNames("sound_effect");
    RecipeKey<Block> BLOCK = BlockComponent.BLOCK.key("block", ComponentRole.OTHER);

    static RecipeFunctionInstance addDropFunction() {
        RecipeComponent<?> rawArgument = new RecipeComponent<Object>() {
            @Override
            public RecipeComponentType<?> type() {
                return BotanyPotsComponents.DROP;
            }

            @Override
            public Codec<Object> codec() {
                return Codec.PASSTHROUGH.<Object>xmap(d -> d, o -> {
                    throw new UnsupportedOperationException("addDrop argument is never encoded");
                });
            }

            @Override
            public TypeInfo typeInfo() {
                return TypeInfo.NONE;
            }
        };

        return new RecipeFunctionInstance("addDrop", new ResolvedRecipeSchemaFunction() {
            @Override
            public List<RecipeComponent<?>> arguments() {
                return List.of(rawArgument);
            }

            @Override
            public void execute(RecipeScriptContext cx, List<Object> args) {
                List<ItemDropProvider> current = cx.recipe().getValue(DROPS);
                List<ItemDropProvider> list = current == null ? new ArrayList<>() : new ArrayList<>(current);
                list.addAll(DROPS.component.wrap(cx, args.getFirst()));
                cx.recipe().setValue(DROPS, list);
            }
        });
    }

    static RecipeFunctionInstance dropFunction() {
        return new RecipeFunctionInstance("drop", new ResolvedRecipeSchemaFunction() {
            @Override
            public List<RecipeComponent<?>> arguments() {
                return List.of(ItemStackComponent.ITEM_STACK.instance(), NumberComponent.FLOAT);
            }

            @Override
            public void execute(RecipeScriptContext cx, List<Object> args) {
                ItemStack stack = ItemStackComponent.ITEM_STACK.instance().wrap(cx, args.getFirst());
                float chance = args.size() > 1 && args.get(1) instanceof Number n ? n.floatValue() : 1F;
                List<ItemDropProvider> current = cx.recipe().getValue(DROPS);
                List<ItemDropProvider> list = current == null ? new ArrayList<>() : new ArrayList<>(current);
                list.add(BotanyPotsComponents.DropComponent.simple(stack, chance));
                cx.recipe().setValue(DROPS, list);
            }
        });
    }

    static RecipeFunctionInstance entityLootDropFunction() {
        return ChainFunctions.function("entityLootDrop", 1, (cx, args) -> {
            JsonObject entity = new JsonObject();
            entity.addProperty("id", String.valueOf(ChainFunctions.arg(args, 0)));
            JsonObject json = new JsonObject();
            json.addProperty("type", "botanypots:entity");
            json.add("entity", entity);
            ChainFunctions.append(cx.recipe(), DROPS, BotanyPotsComponents.DROP.instance().wrap(cx, json));
        });
    }

    static RecipeFunctionInstance lootTableDropFunction() {
        return ChainFunctions.function("lootTableDrop", 1, (cx, args) -> {
            JsonObject json = new JsonObject();
            json.addProperty("type", "botanypots:loot_table");
            json.addProperty("table_id", String.valueOf(ChainFunctions.arg(args, 0)));
            ChainFunctions.append(cx.recipe(), DROPS, BotanyPotsComponents.DROP.instance().wrap(cx, json));
        });
    }

    static RecipeFunctionInstance soundFunction() {
        return ChainFunctions.function("sound", 4, (cx, args) -> {
            Object first = ChainFunctions.arg(args, 0);

            if (args.size() <= 1) {
                cx.recipe().setValue(SOUND_EFFECT, SOUND_EFFECT.component.wrap(cx, first));
                return;
            }

            String categoryName = String.valueOf(ChainFunctions.arg(args, 1)).toUpperCase(Locale.ROOT);
            SoundSource category = SoundSource.BLOCKS;
            boolean found = false;

            for (SoundSource source : SoundSource.values()) {
                if (source.name().equals(categoryName) || source.getName().equalsIgnoreCase(categoryName)) {
                    category = source;
                    found = true;
                    break;
                }
            }

            if (!found) {
                ConsoleJS.SERVER.error(".sound(" + first + ", " + categoryName + "): unknown sound category, using blocks");
            }

            float volume = ChainFunctions.arg(args, 2) instanceof Number n ? n.floatValue() : 1F;
            float pitch = ChainFunctions.arg(args, 3) instanceof Number n ? n.floatValue() : 1F;
            SoundEffect base = SOUND_EFFECT.component.wrap(cx, String.valueOf(first));
            cx.recipe().setValue(SOUND_EFFECT, new SoundEffect(base.sound(), category, volume, pitch));
        });
    }

    static KubeRecipeFactory displayFactory(String name, BotanyPotsDisplayKubeRecipe.Mode mode) {
        return new KubeRecipeFactory(KubeJSInfinityExtras.id("botanypots_" + name), BotanyPotsDisplayKubeRecipe.class, () -> new BotanyPotsDisplayKubeRecipe(mode));
    }

    RecipeKey<Ingredient> CROP_INPUT = INGREDIENT.key("input", ComponentRole.INPUT).functionNames("input", "seed");
    RecipeKey<List<Display>> CROP_DISPLAY = BotanyPotsComponents.CROP_DISPLAY.instance().asListOrSelf().key("display", ComponentRole.OTHER).defaultOptional();

    RecipeSchema CROP = new RecipeSchema(CROP_INPUT, CROP_DISPLAY, CROP_SOIL, DROPS, GROW_TIME, YIELD, LIGHT_LEVEL, FUNCTION, POT_PREDICATE, YIELD_SCALE)
        .factory(displayFactory("crop", BotanyPotsDisplayKubeRecipe.Mode.CROP))
        .constructor(CROP_INPUT)
        .constructor(CROP_INPUT, CROP_DISPLAY)
        .constructor(CROP_INPUT, CROP_SOIL, CROP_DISPLAY)
        .constructor(CROP_INPUT, CROP_SOIL, CROP_DISPLAY, DROPS)
        .constructor(CROP_INPUT, CROP_SOIL, CROP_DISPLAY, DROPS, GROW_TIME)
        .constructor(CROP_INPUT, CROP_SOIL, CROP_DISPLAY, DROPS, GROW_TIME, YIELD)
        .function(dropFunction())
        .function(addDropFunction())
        .function(entityLootDropFunction())
        .function(lootTableDropFunction())
        .uniqueId(CROP_INPUT);

    RecipeKey<Ingredient> DERIVED_INPUT = INGREDIENT.key("input", ComponentRole.INPUT).defaultOptional().functionNames("input", "seed");
    RecipeKey<List<Display>> DERIVED_CROP_DISPLAY = BotanyPotsComponents.CROP_DISPLAY.instance().asListOrSelf().key("display", ComponentRole.OTHER).defaultOptional();

    RecipeSchema BLOCK_DERIVED_CROP = new RecipeSchema(BLOCK, DERIVED_INPUT, CROP_SOIL, GROW_TIME, DERIVED_CROP_DISPLAY, LIGHT_LEVEL, DROPS,
        RENDER_OPTIONS, FUNCTION, POT_PREDICATE, YIELD, YIELD_SCALE)
        .factory(displayFactory("block_derived_crop", BotanyPotsDisplayKubeRecipe.Mode.BLOCK_DERIVED_CROP))
        .constructor(BLOCK)
        .constructor(BLOCK, DERIVED_INPUT)
        .constructor(BLOCK, DERIVED_INPUT, CROP_SOIL)
        .function(dropFunction())
        .function(addDropFunction())
        .function(entityLootDropFunction())
        .function(lootTableDropFunction())
        .uniqueId(BLOCK);

    RecipeKey<Ingredient> SOIL_INPUT = INGREDIENT.key("input", ComponentRole.INPUT);
    RecipeKey<Display> SOIL_DISPLAY = BotanyPotsComponents.DISPLAY.key("display", ComponentRole.OTHER).defaultOptional();

    RecipeSchema SOIL = new RecipeSchema(SOIL_INPUT, SOIL_DISPLAY, GROWTH_MODIFIER, YIELD_MODIFIER, LIGHT_LEVEL)
        .factory(displayFactory("soil", BotanyPotsDisplayKubeRecipe.Mode.SOIL))
        .constructor(SOIL_INPUT)
        .constructor(SOIL_INPUT, SOIL_DISPLAY)
        .constructor(SOIL_INPUT, SOIL_DISPLAY, GROWTH_MODIFIER)
        .constructor(SOIL_INPUT, SOIL_DISPLAY, GROWTH_MODIFIER, YIELD_MODIFIER)
        .uniqueId(SOIL_INPUT);

    RecipeKey<Display> DERIVED_SOIL_DISPLAY = BotanyPotsComponents.DISPLAY.key("display", ComponentRole.OTHER).defaultOptional();

    RecipeSchema BLOCK_DERIVED_SOIL = new RecipeSchema(BLOCK, DERIVED_INPUT, DERIVED_SOIL_DISPLAY, GROWTH_MODIFIER, LIGHT_LEVEL, RENDER_OPTIONS, YIELD_MODIFIER)
        .factory(displayFactory("block_derived_soil", BotanyPotsDisplayKubeRecipe.Mode.BLOCK_DERIVED_SOIL))
        .constructor(BLOCK)
        .constructor(BLOCK, DERIVED_INPUT)
        .uniqueId(BLOCK);

    RecipeKey<Ingredient> HELD_ITEM = INGREDIENT.key("held_item", ComponentRole.INPUT).functionNames("held_item", "item");
    RecipeKey<GrowthAmount> GROWTH = BotanyPotsComponents.GROWTH.key("growth", ComponentRole.OTHER).functionNames("growth", "growth_amount");
    RecipeKey<Integer> COOLDOWN = NumberComponent.INT.key("cooldown", ComponentRole.OTHER).defaultOptional();
    RecipeKey<Boolean> SPAWN_PARTICLES = BooleanComponent.BOOLEAN.key("spawn_particles", ComponentRole.OTHER).defaultOptional().functionNames("spawn_particles", "particles");

    RecipeSchema FERTILIZER = new RecipeSchema(HELD_ITEM, GROWTH, SOIL_ITEM, SEED_ITEM, COOLDOWN, SPAWN_PARTICLES, NOTIFY_SCULK, SOUND_EFFECT)
        .constructor(HELD_ITEM, GROWTH)
        .function(soundFunction())
        .uniqueId(HELD_ITEM);

    RecipeKey<Boolean> DAMAGE_HELD = BooleanComponent.BOOLEAN.key("damage_held", ComponentRole.OTHER).defaultOptional();
    RecipeKey<Boolean> CONSUME_HELD = BooleanComponent.BOOLEAN.key("consume_held", ComponentRole.OTHER).defaultOptional();
    RecipeKey<ItemStack> NEW_SOIL = ItemStackComponent.ITEM_STACK.key("new_soil", ComponentRole.OUTPUT).defaultOptional();
    RecipeKey<ItemStack> NEW_SEED = ItemStackComponent.ITEM_STACK.key("new_seed", ComponentRole.OUTPUT).defaultOptional().functionNames("new_seed", "new_crop");
    RecipeKey<String> EXTRA_DROPS = StringComponent.ID.key("extra_drops", ComponentRole.OTHER).defaultOptional().functionNames("extra_drops", "loot_table");

    RecipeSchema POT_INTERACTION = new RecipeSchema(HELD_ITEM, DAMAGE_HELD, CONSUME_HELD, SOIL_ITEM, SEED_ITEM, NEW_SOIL, NEW_SEED, EXTRA_DROPS, SOUND_EFFECT, NOTIFY_SCULK)
        .constructor(HELD_ITEM)
        .function(soundFunction());
}
