package nadiendev.kjsinfinityextras.compat.curios;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.KubeJSPaths;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.plugin.builtin.event.ServerEvents;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.kubejs.script.data.GeneratedData;
import dev.latvian.mods.kubejs.server.tag.TagKubeEvent;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.ScriptLang;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public class CuriosPlugin implements KubeJSPlugin {
    private static final String CURIO_ICON = "assets/curios/textures/slot/empty_curio_slot.png";

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(CuriosEvents.GROUP);
    }

    @Override
    public void initStartup() {
        CuriosRegistryKubeEvent.clearAll();

        for (String target : new String[]{CuriosRegistryKubeEvent.SLOTS, CuriosRegistryKubeEvent.ENTITIES, CuriosRegistryKubeEvent.ITEMS}) {
            try {
                CuriosEvents.REGISTRY.post(ScriptType.STARTUP, target, new CuriosRegistryKubeEvent(target));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run Curios '{}' startup scripts", target, ex);
            }
        }

        registerPredicates();
        KubeJSInfinityExtras.onCommonSetup(CuriosPlugin::registerCurioItems);
        CuriosSlotChanges.register();
    }

    @Override
    public void afterScriptsLoaded(ScriptManager manager) {
        if (manager.scriptType != ScriptType.SERVER) {
            return;
        }

        for (ResourceKey<? extends Registry<?>> key : List.of(Registries.ITEM, Registries.BLOCK)) {
            @SuppressWarnings("unchecked")
            ResourceKey<Registry<?>> registry = (ResourceKey<Registry<?>>) (Object) key;

            if (!CuriosEvents.TAGS.hasListeners(registry)) {
                continue;
            }

            ServerEvents.TAGS.listenJava(ScriptType.SERVER, registry, event -> {
                if (event instanceof TagKubeEvent tags) {
                    CuriosEvents.TAGS.post(ScriptType.SERVER, registry, new CuriosTagsKubeEvent(tags));
                }

                return null;
            });
        }
    }

    private static void registerCurioItems() {
        for (CurioItemBuilder builder : CuriosRegistryKubeEvent.items().values()) {
            try {
                builder.register();
            } catch (Exception ex) {
                ConsoleJS.STARTUP.error("CuriosEvents.registry('items'): could not make '" + builder.itemId + "' a curio: " + ex.getMessage());
            }
        }
    }

    private static void registerPredicates() {
        for (Map.Entry<ResourceLocation, Predicate<SlotResult>> entry : CuriosRegistryKubeEvent.predicates().entrySet()) {
            registerPredicate(entry.getKey(), entry.getValue());
        }

        for (CurioSlotBuilder builder : CuriosRegistryKubeEvent.slots().values()) {
            if (builder.getPredicate() != null) {
                registerPredicate(builder.predicateId(), builder.getPredicate());
            }
        }
    }

    private static void registerPredicate(ResourceLocation id, Predicate<SlotResult> predicate) {
        try {
            CuriosApi.registerCurioPredicate(id, result -> {
                try {
                    return predicate.test(result);
                } catch (Exception ex) {
                    ConsoleJS.STARTUP.error("CuriosEvents: validator '" + id + "' failed: " + ex.getMessage());
                    return false;
                }
            });
        } catch (Exception ex) {
            ConsoleJS.STARTUP.error("CuriosEvents: could not register validator '" + id + "': " + ex.getMessage());
        }
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        Map<String, Set<String>> slotTags = new LinkedHashMap<>();

        for (CurioItemBuilder builder : CuriosRegistryKubeEvent.items().values()) {
            for (String slot : builder.slotTags()) {
                slotTags.computeIfAbsent(slot, k -> new LinkedHashSet<>()).add(builder.itemId.toString());
            }
        }

        for (CurioSlotBuilder builder : CuriosRegistryKubeEvent.slots().values()) {
            try {
                generator.json(ResourceLocation.fromNamespaceAndPath("kubejs", "curios/slots/" + builder.identifier), builder.toJson());

                Set<String> entities = builder.entitiesOrDefault();

                if (!entities.isEmpty()) {
                    JsonObject json = new JsonObject();
                    JsonArray entityArray = new JsonArray();
                    entities.forEach(entityArray::add);
                    JsonArray slotArray = new JsonArray();
                    slotArray.add(builder.identifier);
                    json.add("entities", entityArray);
                    json.add("slots", slotArray);
                    generator.json(ResourceLocation.fromNamespaceAndPath("kubejs", "curios/entities/slot_" + builder.identifier), json);
                }

                slotTags.computeIfAbsent(builder.identifier, k -> new LinkedHashSet<>()).addAll(builder.items());
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate Curios slot '{}'", builder.identifier, ex);
            }
        }

        for (Map.Entry<String, Set<String>> entry : slotTags.entrySet()) {
            if (entry.getValue().isEmpty()) {
                continue;
            }

            JsonObject tag = new JsonObject();
            tag.addProperty("replace", false);
            JsonArray values = new JsonArray();

            for (String item : entry.getValue()) {
                JsonObject value = new JsonObject();
                value.addProperty("id", item);
                value.addProperty("required", false);
                values.add(value);
            }

            tag.add("values", values);
            generator.json(ResourceLocation.fromNamespaceAndPath("curios", "tags/item/" + entry.getKey()), tag);
        }

        for (CurioEntitiesBuilder builder : CuriosRegistryKubeEvent.entities().values()) {
            try {
                if (builder.isEmpty()) {
                    ConsoleJS.STARTUP.warn("CuriosEvents.registry('entities'): '" + builder.id + "' has no entities or no slots, skipped");
                    continue;
                }

                generator.json(builder.id.withPrefix("curios/entities/"), builder.toJson());
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate Curios entity slots '{}'", builder.id, ex);
            }
        }
    }

    @Override
    public void generateAssets(KubeAssetGenerator generator) {
        Set<ResourceLocation> done = new HashSet<>();
        byte[] fallback = null;

        for (CurioSlotBuilder builder : CuriosRegistryKubeEvent.slots().values()) {
            ResourceLocation icon = builder.iconOrDefault();

            if (icon == null || !done.add(icon) || !ScriptLang.ownsNamespace(icon.getNamespace())) {
                continue;
            }

            Path file = KubeJSPaths.ASSETS.resolve(icon.getNamespace()).resolve("textures").resolve(icon.getPath() + ".png");

            if (Files.exists(file)) {
                continue;
            }

            if (fallback == null) {
                fallback = readCurioIcon();

                if (fallback == null) {
                    return;
                }
            }

            byte[] bytes = fallback;
            generator.add(new GeneratedData(icon.withPath(p -> "textures/" + p + ".png"), () -> bytes));
        }
    }

    private static byte[] readCurioIcon() {
        try {
            IModFileInfo info = ModList.get().getModFileById("curios");

            if (info != null) {
                Path path = info.getFile().findResource(CURIO_ICON.split("/"));

                if (Files.exists(path)) {
                    return Files.readAllBytes(path);
                }
            }

            try (InputStream stream = CuriosApi.class.getClassLoader().getResourceAsStream(CURIO_ICON)) {
                if (stream != null) {
                    return stream.readAllBytes();
                }
            }
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.warn("Could not read Curios' default slot icon", ex);
        }

        return null;
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        for (CurioSlotBuilder builder : CuriosRegistryKubeEvent.slots().values()) {
            try {
                builder.generateLang(event);
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to generate lang for Curios slot '{}'", builder.identifier, ex);
            }
        }
    }
}
