package nadiendev.kjsinfinityextras.compat.hephaestustools;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

final class ToolsLang {
    private static final Map<String, Set<String>> MOD_KEYS = new HashMap<>();

    private ToolsLang() {
    }

    static void add(LangKubeEvent event, String namespace, String fixedKey, @Nullable String customKey, @Nullable String name, @Nullable String fallback) {
        try {
            if (customKey != null) {
                ScriptLang.generateFixed(event, namespace, fixedKey, customKey, name, fixedKey);
            } else if (name != null && !name.isEmpty()) {
                event.add(namespace, fixedKey, name);
            } else if (fallback != null && !fallback.isEmpty() && !modTranslates(namespace, fixedKey)) {
                event.add(namespace, fixedKey, fallback);
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.warn("Could not generate lang entry '{}'", fixedKey, ex);
        }
    }

    static boolean modTranslates(String namespace, String key) {
        return MOD_KEYS.computeIfAbsent(namespace, ToolsLang::loadModKeys).contains(key);
    }

    private static Set<String> loadModKeys(String namespace) {
        try {
            IModFileInfo file = ModList.get().getModFileById(namespace);

            if (file == null) {
                return Set.of();
            }

            Path path = file.getFile().findResource("assets", namespace, "lang", "en_us.json");

            if (!Files.exists(path)) {
                return Set.of();
            }

            try (Reader reader = Files.newBufferedReader(path)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                return Set.copyOf(json.keySet());
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.warn("Could not read the en_us lang file of '{}'", namespace, ex);
            return Set.of();
        }
    }

    static String titleCase(String path) {
        return ScriptLang.titleCase(path);
    }
}
