package nadiendev.kjsinfinityextras.compat.create;

import org.jetbrains.annotations.Nullable;

import java.util.Map;

@FunctionalInterface
public interface StateFunction {
    @Nullable
    Object apply(Map<String, Object> state);
}
