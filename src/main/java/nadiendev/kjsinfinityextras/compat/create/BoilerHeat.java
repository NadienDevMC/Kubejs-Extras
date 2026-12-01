package nadiendev.kjsinfinityextras.compat.create;

import com.simibubi.create.AllTags;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.fluids.tank.BoilerHeaters;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

final class BoilerHeat {
    static final HeatRules<Float> RULES = new HeatRules<>();

    private static final ScriptProvider PROVIDER = new ScriptProvider();
    private static final Map<Block, Optional<BoilerHeater>> FALLBACKS = new ConcurrentHashMap<>();
    private static boolean installed;
    @Nullable
    private static List<SimpleRegistry.Provider<Block, BoilerHeater>> providers;
    @Nullable
    private static Runnable registryInvalidate;

    private BoilerHeat() {
    }

    static synchronized void install() {
        if (installed || RULES.isEmpty()) {
            return;
        }

        installed = true;
        SimpleRegistry<Block, BoilerHeater> registry = BoilerHeater.REGISTRY;

        try {
            providers = castList(field(registry.getClass(), "providers").get(registry));
            Map<Block, BoilerHeater> registrations = castMap(field(registry.getClass(), "registrations").get(registry));

            synchronized (registry) {
                for (Map.Entry<Block, BoilerHeater> entry : registrations.entrySet()) {
                    entry.setValue(new Wrapped(entry.getValue()));
                }
            }
        } catch (Throwable ex) {
            providers = null;
            KubeJSInfinityExtras.LOGGER.warn("Could not reach Create's boiler heater registrations; scripts can add heaters but not override the blaze burner", ex);
        }

        try {
            registry.registerProvider(PROVIDER);
            registry.invalidate();
            KubeJSInfinityExtras.LOGGER.info("CreateHeatEvents: {} boiler heater rule(s) installed", RULES.size());
        } catch (Throwable ex) {
            ConsoleJS.STARTUP.error("CreateHeatEvents.registry('boiler'): could not register the script heaters", ex);
        }
    }

    static void invalidate() {
        RULES.invalidate();
        FALLBACKS.clear();

        Runnable invalidate = registryInvalidate;

        if (invalidate != null) {
            invalidate.run();
        }
    }

    private static float fallbackHeat(Level level, BlockPos pos, BlockState state) {
        List<SimpleRegistry.Provider<Block, BoilerHeater>> list = providers;

        if (list == null) {
            return AllTags.AllBlockTags.PASSIVE_BOILER_HEATERS.matches(state) ? BoilerHeaters.passive(level, pos, state) : BoilerHeater.NO_HEAT;
        }

        Optional<BoilerHeater> heater = FALLBACKS.computeIfAbsent(state.getBlock(), block -> {
            List<SimpleRegistry.Provider<Block, BoilerHeater>> snapshot;

            synchronized (BoilerHeater.REGISTRY) {
                snapshot = new ArrayList<>(list);
            }

            for (SimpleRegistry.Provider<Block, BoilerHeater> provider : snapshot) {
                if (provider != PROVIDER) {
                    BoilerHeater value = provider.get(block);

                    if (value != null) {
                        return Optional.of(value);
                    }
                }
            }

            return Optional.empty();
        });

        return heater.map(h -> h.getHeat(level, pos, state)).orElse((float) BoilerHeater.NO_HEAT);
    }

    static Float convert(Object value) {
        if (value instanceof Number number) {
            return number.floatValue();
        }

        if (value instanceof Boolean bool) {
            return bool ? (float) BoilerHeater.PASSIVE_HEAT : (float) BoilerHeater.NO_HEAT;
        }

        throw new IllegalArgumentException("'" + value + "' is not a boiler heat (a number: -1 none, 0 passive, 1+ active)");
    }

    private static final class ScriptProvider implements SimpleRegistry.Provider<Block, BoilerHeater> {
        private final BoilerHeater heater = (level, pos, state) -> {
            Float value = RULES.get(state);
            return value != null ? value : fallbackHeat(level, pos, state);
        };

        @Nullable
        @Override
        public BoilerHeater get(Block block) {
            return RULES.covers(block) ? heater : null;
        }

        @Override
        public void onRegister(Runnable invalidate) {
            registryInvalidate = invalidate;
        }
    }

    private record Wrapped(BoilerHeater original) implements BoilerHeater {
        @Override
        public float getHeat(Level level, BlockPos pos, BlockState state) {
            Float value = RULES.get(state);
            return value != null ? value : original.getHeat(level, pos, state);
        }
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }

        throw new NoSuchFieldException(name);
    }

    @SuppressWarnings("unchecked")
    private static List<SimpleRegistry.Provider<Block, BoilerHeater>> castList(Object value) {
        return (List<SimpleRegistry.Provider<Block, BoilerHeater>>) value;
    }

    @SuppressWarnings("unchecked")
    private static Map<Block, BoilerHeater> castMap(Object value) {
        return (Map<Block, BoilerHeater>) value;
    }
}
