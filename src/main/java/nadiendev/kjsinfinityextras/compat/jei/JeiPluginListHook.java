package nadiendev.kjsinfinityextras.compat.jei;

import mezz.jei.api.IModPlugin;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

final class JeiPluginListHook {
    private static boolean installed;
    private static boolean failed;

    private JeiPluginListHook() {
    }

    static boolean install() {
        if (installed) {
            return true;
        }

        if (failed) {
            return false;
        }

        try {
            List<IModPlugin> plugins = findPluginList();

            for (int i = 0; i < plugins.size(); i++) {
                IModPlugin plugin = plugins.get(i);

                if (plugin != null && !(plugin instanceof FilteringModPlugin)) {
                    plugins.set(i, new FilteringModPlugin(plugin));
                }
            }

            installed = true;
            KubeJSInfinityExtras.LOGGER.info("KubeJS Infinity Extras: wrapped {} JEI plugins, JEIEvents.denyCategories / denyRecipes filter registration early", plugins.size());
            return true;
        } catch (Throwable ex) {
            failed = true;
            KubeJSInfinityExtras.LOGGER.warn("KubeJS Infinity Extras: could not reach JEI's plugin list; denied JEI categories and recipes will be hidden after loading instead", ex);
            return false;
        }
    }

    static boolean restartJei() {
        try {
            Method method = Class.forName("mezz.jei.common.Internal").getMethod("restartJei");
            method.invoke(null);
            return true;
        } catch (Throwable ex) {
            KubeJSInfinityExtras.LOGGER.warn("KubeJS Infinity Extras: could not restart JEI", ex);
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<IModPlugin> findPluginList() throws ReflectiveOperationException {
        Class<?> internal = Class.forName("mezz.jei.common.Internal");
        Field restartField = internal.getDeclaredField("restartJeiRunnable");
        restartField.setAccessible(true);
        Object restart = require(restartField.get(null), "Internal.restartJeiRunnable");

        Object observer = require(findCaptured(restart, Class.forName("mezz.jei.neoforge.startup.StartEventObserver")), "StartEventObserver");
        Field startField = observer.getClass().getDeclaredField("startRunnable");
        startField.setAccessible(true);
        Object start = require(startField.get(observer), "StartEventObserver.startRunnable");

        Class<?> starterClass = Class.forName("mezz.jei.library.startup.JeiStarter");
        Object starter = require(findCaptured(start, starterClass), "JeiStarter");
        Field pluginsField = starterClass.getDeclaredField("plugins");
        pluginsField.setAccessible(true);
        return (List<IModPlugin>) require(pluginsField.get(starter), "JeiStarter.plugins");
    }

    @Nullable
    private static Object findCaptured(Object holder, Class<?> type) throws IllegalAccessException {
        if (type.isInstance(holder)) {
            return holder;
        }

        for (Class<?> c = holder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) {
                    continue;
                }

                field.setAccessible(true);
                Object value = field.get(holder);

                if (type.isInstance(value)) {
                    return value;
                }
            }
        }

        return null;
    }

    private static Object require(@Nullable Object value, String what) {
        if (value == null) {
            throw new IllegalStateException(what + " not found");
        }

        return value;
    }
}
