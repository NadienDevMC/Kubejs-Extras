package nadiendev.kjsinfinityextras.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.latvian.mods.kubejs.KubeJSPaths;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.core.BlockKJS;
import dev.latvian.mods.kubejs.core.ItemKJS;
import dev.latvian.mods.kubejs.registry.BuilderBase;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

public final class ScriptLang {
    private ScriptLang() {
    }

    public static String titleCase(String path) {
        String name = path.substring(path.lastIndexOf('/') + 1);
        StringBuilder out = new StringBuilder();

        for (String part : name.split("_")) {
            if (part.isEmpty()) {
                continue;
            }

            if (!out.isEmpty()) {
                out.append(' ');
            }

            out.append(part.substring(0, 1).toUpperCase(Locale.ROOT)).append(part.substring(1));
        }

        return out.toString();
    }

    public static boolean ownsNamespace(String namespace) {
        return "kubejs".equals(namespace) || !ModList.get().isLoaded(namespace);
    }

    @Nullable
    public static String translationKey(@Nullable Component component) {
        return component != null && component.getContents() instanceof TranslatableContents translatable ? translatable.getKey() : null;
    }

    public static void generate(LangKubeEvent event, String namespace, String key, @Nullable String customKey, @Nullable String name, String idPath) {
        String value = name;

        if (value == null && (customKey != null || ownsNamespace(namespace))) {
            value = titleCase(idPath);
        }

        if (value != null && !value.isEmpty()) {
            event.add(namespace, key, value);
        }
    }

    public static void generateFixed(LangKubeEvent event, String namespace, String fixedKey, @Nullable String customKey, @Nullable String name, String idPath) {
        if (customKey != null) {
            copyUserTranslations(event, namespace, fixedKey, customKey);
        }

        generate(event, namespace, fixedKey, customKey, name, idPath);
    }

    public static <T> T applyKey(T object, @Nullable String key) {
        if (key != null) {
            if (object instanceof ItemKJS item) {
                item.kjs$setNameKey(key);
            } else if (object instanceof BlockKJS block) {
                block.kjs$setNameKey(key);
            }
        }

        return object;
    }

    public static boolean generatesBuilderLang(BuilderBase<?> builder, @Nullable String customKey) {
        return true;
    }

    private static void copyUserTranslations(LangKubeEvent event, String namespace, String targetKey, String sourceKey) {
        Path assets = KubeJSPaths.ASSETS;

        if (!Files.isDirectory(assets)) {
            return;
        }

        try (Stream<Path> namespaces = Files.list(assets)) {
            for (Path dir : namespaces.toList()) {
                Path langDir = dir.resolve("lang");

                if (!Files.isDirectory(langDir)) {
                    continue;
                }

                List<Path> files;

                try (Stream<Path> stream = Files.list(langDir)) {
                    files = stream.filter(p -> p.getFileName().toString().endsWith(".json")).toList();
                }

                for (Path file : files) {
                    String locale = file.getFileName().toString();
                    locale = locale.substring(0, locale.length() - 5).toLowerCase(Locale.ROOT);

                    try (Reader reader = Files.newBufferedReader(file)) {
                        JsonElement json = JsonParser.parseReader(reader);

                        if (json instanceof JsonObject object && object.get(sourceKey) instanceof JsonElement value && value.isJsonPrimitive()) {
                            Map<LangKubeEvent.Key, String> map = event.map();
                            map.put(new LangKubeEvent.Key(namespace, locale, targetKey), value.getAsString());
                        }
                    } catch (Exception ex) {
                        KubeJSInfinityExtras.LOGGER.warn("Could not read lang file {}", file, ex);
                    }
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.warn("Could not copy translations of '{}' to '{}'", sourceKey, targetKey, ex);
        }
    }
}
