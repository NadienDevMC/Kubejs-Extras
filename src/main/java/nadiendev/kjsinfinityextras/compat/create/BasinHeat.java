package nadiendev.kjsinfinityextras.compat.create;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Locale;

public final class BasinHeat {
    public static final String MIXIN_APPLIED_PROPERTY = "kjsinfinityextras.create.basinMixinApplied";

    static final HeatRules<HeatLevel> RULES = new HeatRules<>();

    private BasinHeat() {
    }

    @Nullable
    public static HeatLevel scriptHeat(BlockState state) {
        try {
            return RULES.get(state);
        } catch (Throwable ex) {
            return null;
        }
    }

    static boolean mixinApplied() {
        return Boolean.getBoolean(MIXIN_APPLIED_PROPERTY);
    }

    @Nullable
    static HeatLevel parse(@Nullable Object value) {
        if (value instanceof HeatLevel level) {
            return level;
        }

        if (value instanceof CharSequence text) {
            String name = text.toString().trim().toUpperCase(Locale.ROOT);

            for (HeatLevel level : HeatLevel.values()) {
                if (level.name().equals(name)) {
                    return level;
                }
            }
        }

        return null;
    }

    static HeatLevel convert(Object value) {
        HeatLevel level = parse(value);

        if (level == null) {
            throw new IllegalArgumentException("'" + value + "' is not a heat level (none, smouldering, fading, kindled, seething)");
        }

        return level;
    }
}
