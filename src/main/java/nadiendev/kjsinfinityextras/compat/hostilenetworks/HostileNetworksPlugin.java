package nadiendev.kjsinfinityextras.compat.hostilenetworks;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.latvian.mods.kubejs.KubeJSPaths;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class HostileNetworksPlugin implements KubeJSPlugin {
    private static final Set<String> BUILTIN_TIERS = Set.of("faulty", "basic", "advanced", "superior", "self_aware");

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(HostileNetworksEvents.GROUP);
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.ITEM, reg -> reg.add(ResourceLocation.fromNamespaceAndPath("hostilenetworks", "prediction"), PredictionItemBuilder.class, PredictionItemBuilder::new));
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        bindings.add("HostileNetworksItems", HostileNetworksItems.class);
    }

    @Override
    public void initStartup() {
        for (String category : HostileNetworksRegistryKubeEvent.CATEGORIES) {
            try {
                HostileNetworksEvents.REGISTRY.post(ScriptType.STARTUP, category, new HostileNetworksRegistryKubeEvent(category));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run HostileNetworksEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        for (DataModelBuilder builder : HostileNetworksRegistryKubeEvent.MODELS.values()) {
            try {
                generator.json(builder.id.withPrefix("data_models/"), builder.toJson());
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate Hostile Neural Networks data model '{}'", builder.id, ex);
            }
        }

        for (ResourceLocation id : HostileNetworksRegistryKubeEvent.REMOVED_MODELS) {
            generator.json(id.withPrefix("data_models/"), HnnJson.falseCondition());
        }

        for (ModelTierBuilder builder : HostileNetworksRegistryKubeEvent.TIERS.values()) {
            try {
                generator.json(builder.id.withPrefix("model_tiers/"), builder.toJson());
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate Hostile Neural Networks model tier '{}'", builder.id, ex);
            }
        }

        for (ResourceLocation id : HostileNetworksRegistryKubeEvent.REMOVED_TIERS) {
            generator.json(id.withPrefix("model_tiers/"), HnnJson.falseCondition());
        }
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        for (DataModelBuilder builder : HostileNetworksRegistryKubeEvent.MODELS.values()) {
            String name = builder.nameText();

            if (name != null) {
                event.add(builder.id.getNamespace(), builder.generatedNameKey(), name);
            }

            String trivia = builder.triviaText();

            if (trivia != null) {
                event.add(builder.id.getNamespace(), builder.generatedTriviaKey(), trivia);
            }
        }

        Map<String, String> userLang = null;

        for (ModelTierBuilder builder : HostileNetworksRegistryKubeEvent.TIERS.values()) {
            String name = builder.displayName();

            if (builder.customLang() != null) {
                if (userLang == null) {
                    userLang = readUserLang("en_us");
                }

                String text = userLang.get(builder.customLang());

                if (text != null) {
                    name = text;
                } else {
                    KubeJSInfinityExtras.LOGGER.warn("Model tier '{}': translation key '{}' not found in kubejs/assets/*/lang/en_us.json", builder.id, builder.customLang());
                }
            }

            if (name == null && !BUILTIN_TIERS.contains(builder.id.getPath())) {
                name = titleCase(builder.id.getPath());
            }

            if (name != null) {
                event.add("hostilenetworks", builder.langKey(), name);
            }
        }
    }

    private static Map<String, String> readUserLang(String locale) {
        Map<String, String> map = new HashMap<>();

        try (Stream<Path> namespaces = Files.list(KubeJSPaths.ASSETS)) {
            for (Path ns : namespaces.toList()) {
                Path file = ns.resolve("lang").resolve(locale + ".json");

                if (Files.isRegularFile(file)) {
                    try (Reader reader = Files.newBufferedReader(file)) {
                        JsonElement json = JsonParser.parseReader(reader);

                        if (json instanceof JsonObject object) {
                            object.entrySet().forEach(e -> map.put(e.getKey(), e.getValue().getAsString()));
                        }
                    } catch (Exception ex) {
                        KubeJSInfinityExtras.LOGGER.error("Failed to read {}", file, ex);
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return map;
    }

    private static String titleCase(String path) {
        StringBuilder out = new StringBuilder();

        for (String part : path.split("[_/]")) {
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
}
