package nadiendev.kjsinfinityextras.compat.create;

import dev.latvian.mods.kubejs.script.ConsoleJS;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

final class HeatRules<T> {
    @FunctionalInterface
    interface Value<T> {
        @Nullable
        T get(BlockState state);
    }

    record Rule<T>(HeatTarget target, Value<T> value) {
    }

    private final List<Rule<T>> rules = new CopyOnWriteArrayList<>();
    private final Map<Block, List<Rule<T>>> perBlock = new ConcurrentHashMap<>();

    void add(HeatTarget target, Value<T> value) {
        rules.add(new Rule<>(target, value));
        perBlock.clear();
    }

    void clear() {
        rules.clear();
        perBlock.clear();
    }

    boolean isEmpty() {
        return rules.isEmpty();
    }

    int size() {
        return rules.size();
    }

    void invalidate() {
        perBlock.clear();
    }

    boolean covers(Block block) {
        return !rules.isEmpty() && !forBlock(block).isEmpty();
    }

    @Nullable
    T get(BlockState state) {
        if (rules.isEmpty()) {
            return null;
        }

        List<Rule<T>> applicable = forBlock(state.getBlock());

        for (int i = applicable.size() - 1; i >= 0; i--) {
            Rule<T> rule = applicable.get(i);

            if (rule.target().matchesProperties(state)) {
                T value = rule.value().get(state);

                if (value != null) {
                    return value;
                }
            }
        }

        return null;
    }

    private List<Rule<T>> forBlock(Block block) {
        return perBlock.computeIfAbsent(block, b -> {
            List<Rule<T>> list = new ArrayList<>();

            for (Rule<T> rule : rules) {
                if (rule.target().appliesTo(b)) {
                    list.add(rule);
                }
            }

            return list.isEmpty() ? List.of() : List.copyOf(list);
        });
    }

    static <T> Value<T> scripted(String event, String source, StateFunction function, Function<Object, T> convert) {
        AtomicBoolean reported = new AtomicBoolean();

        return state -> {
            try {
                Object result = function.apply(HeatTarget.describe(state));
                return result == null ? null : convert.apply(result);
            } catch (Throwable ex) {
                if (reported.compareAndSet(false, true)) {
                    ConsoleJS.STARTUP.error(event + ": byState('" + source + "') callback failed, falling back to the default heat", ex);
                }

                return null;
            }
        };
    }
}
