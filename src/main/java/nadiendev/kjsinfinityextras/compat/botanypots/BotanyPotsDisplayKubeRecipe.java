package nadiendev.kjsinfinityextras.compat.botanypots;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.BlockWrapper;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.rhino.Context;
import net.darkhax.botanypots.common.api.data.display.types.Display;
import net.darkhax.botanypots.common.api.data.display.types.DisplayType;
import net.darkhax.botanypots.common.impl.data.display.types.AgingDisplayState;
import net.darkhax.botanypots.common.impl.data.display.types.BasicOptions;
import net.darkhax.botanypots.common.impl.data.display.types.SimpleDisplayState;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BotanyPotsDisplayKubeRecipe extends KubeRecipe {
    public static final String SIMPLE = "botanypots:simple";
    public static final String AGING = "botanypots:aging";
    public static final String TRANSITIONAL = "botanypots:transitional";
    public static final String TEXTURED_CUBE = "botanypots:textured_cube";
    public static final String ENTITY = "botanypots:entity";

    public enum Mode {
        CROP(true, false),
        BLOCK_DERIVED_CROP(true, true),
        SOIL(false, false),
        BLOCK_DERIVED_SOIL(false, true);

        final boolean crop;
        final boolean derived;

        Mode(boolean crop, boolean derived) {
            this.crop = crop;
            this.derived = derived;
        }

        @SuppressWarnings("unchecked")
        RecipeKey<List<Display>> listKey() {
            return switch (this) {
                case CROP -> BotanyPotsSchemas.CROP_DISPLAY;
                case BLOCK_DERIVED_CROP -> BotanyPotsSchemas.DERIVED_CROP_DISPLAY;
                default -> throw new IllegalStateException();
            };
        }

        RecipeKey<Display> singleKey() {
            return switch (this) {
                case SOIL -> BotanyPotsSchemas.SOIL_DISPLAY;
                case BLOCK_DERIVED_SOIL -> BotanyPotsSchemas.DERIVED_SOIL_DISPLAY;
                default -> throw new IllegalStateException();
            };
        }
    }

    private static final class Draft {
        String type;
        boolean typeExplicit;
        String block;

        JsonObject existing;
        final JsonObject fields = new JsonObject();

        int index = -1;

        boolean hasType() {
            return typeExplicit || existing != null;
        }

        boolean hasBlock() {
            return block != null || existing != null;
        }

        String currentType() {
            if (typeExplicit) {
                return type;
            }

            if (existing != null && existing.has("type")) {
                return existing.get("type").getAsString();
            }

            return block != null ? SIMPLE : null;
        }
    }

    private final Mode mode;
    private Draft draft;

    public BotanyPotsDisplayKubeRecipe(Mode mode) {
        this.mode = mode;
    }

    public BotanyPotsDisplayKubeRecipe type(Context cx, String type) {
        String id = type.indexOf(':') < 0 ? "botanypots:" + type : type;

        boolean blockless = !id.equals(SIMPLE) && !id.equals(AGING);

        if (draft == null || draft.hasType() || blockless && draft.block != null) {
            draft = new Draft();
        }

        draft.type = id;
        draft.typeExplicit = true;
        return commit(cx);
    }

    public BotanyPotsDisplayKubeRecipe blockState(Context cx, String state) {
        if (draft == null || draft.hasBlock()) {
            draft = new Draft();
        }

        draft.block = state;
        return commit(cx);
    }

    public BotanyPotsDisplayKubeRecipe block_state(Context cx, String state) {
        return blockState(cx, state);
    }

    public BotanyPotsDisplayKubeRecipe texture(Context cx, String texture) {
        return setField(cx, "texture", new JsonPrimitive(texture));
    }

    public BotanyPotsDisplayKubeRecipe entity(Context cx, Object entity) {
        JsonElement json;

        if (BotanyPotsComponents.isText(entity)) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", BotanyPotsComponents.text(entity));
            json = obj;
        } else {
            json = JsonUtils.of(cx, BotanyPotsComponents.unwrap(entity));
        }

        return setField(cx, "entity", json);
    }

    public BotanyPotsDisplayKubeRecipe spinSpeed(Context cx, int speed) {
        return setField(cx, "spin_speed", new JsonPrimitive(speed));
    }

    public BotanyPotsDisplayKubeRecipe shouldTick(Context cx, boolean tick) {
        return setField(cx, "should_tick", new JsonPrimitive(tick));
    }

    public BotanyPotsDisplayKubeRecipe phases(Context cx, Object... phases) {
        RecipeScriptContext rcx = new RecipeScriptContext.Impl(cx, this);
        JsonArray array = new JsonArray();

        for (Object phase : flatten(phases)) {
            Display display = displayComponent().wrap(rcx, phase);
            array.add(encode(rcx, DisplayType.DISPLAY_STATE_CODEC, display));
        }

        return setField(cx, "phases", array);
    }

    public BotanyPotsDisplayKubeRecipe display(Context cx, Object value) {
        RecipeScriptContext rcx = new RecipeScriptContext.Impl(cx, this);
        draft = null;

        if (mode.crop) {
            setValue(mode.listKey(), new ArrayList<>(mode.listKey().component.wrap(rcx, value)));
        } else {
            setValue(mode.singleKey(), mode.singleKey().component.wrap(rcx, value));
        }

        return this;
    }

    public BotanyPotsDisplayKubeRecipe addDisplay(Context cx, Object value) {
        if (!mode.crop) {
            return display(cx, value);
        }

        RecipeScriptContext rcx = new RecipeScriptContext.Impl(cx, this);
        draft = null;
        List<Display> list = currentList();
        list.addAll(mode.listKey().component.wrap(rcx, value));
        setValue(mode.listKey(), list);
        return this;
    }

    public BotanyPotsDisplayKubeRecipe options(Context cx, Object options) {
        JsonElement json = JsonUtils.of(cx, BotanyPotsComponents.unwrap(options));

        if (!(json instanceof JsonObject obj)) {
            throw new IllegalArgumentException("Render options must be an object, got " + json);
        }

        for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
            option(cx, entry.getKey(), entry.getValue());
        }

        return this;
    }

    public BotanyPotsDisplayKubeRecipe renderOptions(Context cx, Object options) {
        return options(cx, options);
    }

    public BotanyPotsDisplayKubeRecipe renderFluid(Context cx, boolean render) {
        return option(cx, "render_fluid", new JsonPrimitive(render));
    }

    public BotanyPotsDisplayKubeRecipe renderFluid(Context cx) {
        return renderFluid(cx, true);
    }

    public BotanyPotsDisplayKubeRecipe scale(Context cx, Object... values) {
        return option(cx, "scale", vector(values));
    }

    public BotanyPotsDisplayKubeRecipe offset(Context cx, Object... values) {
        return option(cx, "offset", vector(values));
    }

    public BotanyPotsDisplayKubeRecipe rotation(Context cx, Object... rotations) {
        JsonArray array = new JsonArray();

        for (Object rotation : flatten(rotations)) {
            array.add(BotanyPotsComponents.text(rotation).toUpperCase(Locale.ROOT));
        }

        return option(cx, "rotation", array);
    }

    public BotanyPotsDisplayKubeRecipe rotations(Context cx, Object... rotations) {
        return rotation(cx, rotations);
    }

    public BotanyPotsDisplayKubeRecipe color(Context cx, Object... values) {
        List<Object> list = flatten(values);
        JsonElement json;

        if (list.size() >= 3) {
            JsonObject obj = new JsonObject();
            obj.addProperty("red", ((Number) list.get(0)).intValue());
            obj.addProperty("green", ((Number) list.get(1)).intValue());
            obj.addProperty("blue", ((Number) list.get(2)).intValue());
            obj.addProperty("alpha", list.size() > 3 ? ((Number) list.get(3)).intValue() : 255);
            json = obj;
        } else if (list.size() == 1 && list.getFirst() instanceof Number n) {
            long packed = n.longValue();
            JsonObject obj = new JsonObject();
            obj.addProperty("alpha", packed > 0xFFFFFFL || packed < 0 ? (int) (packed >> 24 & 0xFF) : 255);
            obj.addProperty("red", (int) (packed >> 16 & 0xFF));
            obj.addProperty("green", (int) (packed >> 8 & 0xFF));
            obj.addProperty("blue", (int) (packed & 0xFF));
            json = obj;
        } else if (list.size() == 1 && BotanyPotsComponents.isText(list.getFirst())) {
            String s = BotanyPotsComponents.text(list.getFirst());
            json = new JsonPrimitive(s.startsWith("#") ? s : "#" + s);
        } else if (list.size() == 1) {
            json = JsonUtils.of(cx, list.getFirst());
        } else {
            throw new IllegalArgumentException("Invalid color " + list);
        }

        return option(cx, "color", json);
    }

    public BotanyPotsDisplayKubeRecipe tint(Context cx, Object... values) {
        return color(cx, values);
    }

    public BotanyPotsDisplayKubeRecipe faces(Context cx, Object... faces) {
        JsonArray array = new JsonArray();

        for (Object face : flatten(faces)) {
            array.add(BotanyPotsComponents.text(face).toLowerCase(Locale.ROOT));
        }

        return option(cx, "faces", array);
    }

    private BotanyPotsComponents.DisplayComponent displayComponent() {
        return (BotanyPotsComponents.DisplayComponent) (mode.crop ? BotanyPotsComponents.CROP_DISPLAY : BotanyPotsComponents.DISPLAY).instance();
    }

    private List<Display> currentList() {
        List<Display> current = getValue(mode.listKey());
        return current == null ? new ArrayList<>() : new ArrayList<>(current);
    }

    private BotanyPotsDisplayKubeRecipe setField(Context cx, String key, JsonElement value) {
        Draft d = editableDraft(new RecipeScriptContext.Impl(cx, this));

        if (d == null) {
            throw new IllegalStateException("." + key + "() needs a display: call .type(...) first");
        }

        d.fields.add(key, value);
        return commit(cx);
    }

    private BotanyPotsDisplayKubeRecipe option(Context cx, String key, JsonElement value) {
        RecipeScriptContext rcx = new RecipeScriptContext.Impl(cx, this);
        Draft d = editableDraft(rcx);

        if (d == null) {
            if (!mode.derived) {
                throw new IllegalStateException("Render options need a display: call .blockState(...) / .type(...) or pass a display first");
            }

            BasicOptions current = getValue(BotanyPotsSchemas.RENDER_OPTIONS);
            JsonObject json = current == null ? new JsonObject() : encode(rcx, BasicOptions.CODEC, current).getAsJsonObject();
            json.add(key, value);
            setValue(BotanyPotsSchemas.RENDER_OPTIONS, parse(rcx, BasicOptions.CODEC, json, "render options"));
            return this;
        }

        String type = d.currentType();

        if (ENTITY.equals(type)) {
            if (!key.equals("scale") && !key.equals("offset")) {
                throw new IllegalArgumentException("Entity displays have no '" + key + "' option (only scale, offset, spinSpeed, shouldTick)");
            }

            d.fields.add(key, value);
        } else if (TRANSITIONAL.equals(type)) {
            throw new IllegalArgumentException("Transitional displays have no render options; set them on each phase");
        } else {
            JsonObject options = d.fields.has("options") ? d.fields.getAsJsonObject("options") : new JsonObject();
            options.add(key, value);
            d.fields.add("options", options);
        }

        return commit(cx);
    }

    private Draft editableDraft(RecipeScriptContext rcx) {
        if (draft != null) {
            return draft;
        }

        Display last;
        int index;

        if (mode.crop) {
            List<Display> list = currentList();

            if (list.isEmpty()) {
                return null;
            }

            index = list.size() - 1;
            last = list.get(index);
        } else {
            last = getValue(mode.singleKey());
            index = 0;

            if (last == null) {
                return null;
            }
        }

        draft = new Draft();
        draft.existing = encode(rcx, DisplayType.DISPLAY_STATE_CODEC, last).getAsJsonObject();
        draft.index = index;
        return draft;
    }

    private BotanyPotsDisplayKubeRecipe commit(Context cx) {
        RecipeScriptContext rcx = new RecipeScriptContext.Impl(cx, this);
        JsonObject json = build(rcx, draft);

        if (json == null) {
            return this;
        }

        Display display = parse(rcx, DisplayType.DISPLAY_STATE_CODEC, json, "display");

        if (mode.crop) {
            List<Display> list = currentList();

            if (draft.index < 0 || draft.index >= list.size()) {
                list.add(display);
                draft.index = list.size() - 1;
            } else {
                list.set(draft.index, display);
            }

            setValue(mode.listKey(), list);
        } else {
            setValue(mode.singleKey(), display);
        }

        return this;
    }

    private JsonObject build(RecipeScriptContext rcx, Draft d) {
        JsonObject out;

        if (d.block != null) {
            Display base;

            if (!d.typeExplicit) {
                base = displayComponent().wrap(rcx, d.block);
            } else {
                BlockState state = BlockWrapper.parseBlockState(rcx.registries(), d.block);
                base = switch (d.type) {
                    case SIMPLE -> new SimpleDisplayState(state, BasicOptions.ofDefault());
                    case AGING -> new AgingDisplayState(state.getBlock(), BasicOptions.ofDefault());
                    default -> throw new IllegalArgumentException("Display type " + d.type + " doesn't use a block state"
                        + " (textured_cube: .texture(), entity: .entity(), transitional: .phases())");
                };
            }

            out = encode(rcx, DisplayType.DISPLAY_STATE_CODEC, base).getAsJsonObject();
        } else if (d.existing != null) {
            out = d.existing.deepCopy();
        } else {
            out = new JsonObject();
        }

        if (d.typeExplicit) {
            out.addProperty("type", d.type);
        }

        for (Map.Entry<String, JsonElement> entry : d.fields.entrySet()) {
            if (entry.getKey().equals("options") && out.get("options") instanceof JsonObject options) {
                JsonObject merged = options.deepCopy();
                entry.getValue().getAsJsonObject().entrySet().forEach(e -> merged.add(e.getKey(), e.getValue()));
                out.add("options", merged);
            } else {
                out.add(entry.getKey(), entry.getValue());
            }
        }

        if (!out.has("type")) {
            return null;
        }

        String required = switch (out.get("type").getAsString()) {
            case SIMPLE -> "block_state";
            case AGING -> "block";
            case TEXTURED_CUBE -> "texture";
            case ENTITY -> "entity";
            case TRANSITIONAL -> "phases";
            default -> null;
        };

        return required == null || out.has(required) ? out : null;
    }

    private static JsonElement vector(Object[] values) {
        List<Object> list = flatten(values);
        JsonArray array = new JsonArray();

        if (list.size() == 1 && list.getFirst() instanceof Number n) {
            for (int i = 0; i < 3; i++) {
                array.add(n.floatValue());
            }
        } else if (list.size() == 3) {
            for (Object o : list) {
                array.add(((Number) o).floatValue());
            }
        } else {
            throw new IllegalArgumentException("Expected one number or x, y, z, got " + list);
        }

        return array;
    }

    private static List<Object> flatten(Object[] values) {
        List<Object> out = new ArrayList<>();

        for (Object value : values) {
            Object v = BotanyPotsComponents.unwrap(value);

            if (v instanceof Collection<?> c) {
                c.forEach(o -> out.add(BotanyPotsComponents.unwrap(o)));
            } else if (v instanceof JsonArray a) {
                a.forEach(e -> out.add(e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() ? e.getAsNumber() : e.isJsonPrimitive() ? e.getAsString() : e));
            } else if (v instanceof Object[] a) {
                for (Object o : a) {
                    out.add(BotanyPotsComponents.unwrap(o));
                }
            } else if (v != null) {
                out.add(v);
            }
        }

        return out;
    }

    private static <T> JsonElement encode(RecipeScriptContext rcx, Codec<T> codec, T value) {
        return codec.encodeStart(rcx.ops().json(), value).getOrThrow(msg -> new IllegalArgumentException("Can't encode " + value + ": " + msg));
    }

    private static <T> T parse(RecipeScriptContext rcx, Codec<T> codec, JsonObject json, String what) {
        return codec.parse(rcx.ops().json(), json).getOrThrow(msg -> new IllegalArgumentException("Invalid Botany Pots " + what + " " + json + ": " + msg));
    }
}
