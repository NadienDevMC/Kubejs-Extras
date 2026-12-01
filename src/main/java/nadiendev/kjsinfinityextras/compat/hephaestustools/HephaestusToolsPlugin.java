package nadiendev.kjsinfinityextras.compat.hephaestustools;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.hephaestus.HephaestusJson;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public class HephaestusToolsPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "hephaestus_tools";

    @Override
    public void init() {
        IEventBus bus = ModList.get().getModContainerById(KubeJSInfinityExtras.MOD_ID).map(ModContainer::getEventBus).orElse(null);

        if (bus != null) {
            bus.addListener(HephaestusToolsPlugin::registerModifiers);
        } else {
            KubeJSInfinityExtras.LOGGER.error("Could not find the KubeJS Infinity Extras event bus; scripted Hephaestus Tools modifiers won't be added");
        }
    }

    private static void registerModifiers(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (ModifierBuilder builder : ModifierBuilder.ALL.values()) {
                try {
                    builder.register();
                } catch (Exception ex) {
                    HephaestusJson.error("Failed to add Hephaestus Tools modifier '" + builder.id + "'", ex);
                }
            }
        });
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(HephaestusToolsEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String category : HephaestusToolsRegistryKubeEvent.CATEGORIES) {
            try {
                HephaestusToolsEvents.REGISTRY.post(ScriptType.STARTUP, category, new HephaestusToolsRegistryKubeEvent(category));
            } catch (Exception ex) {
                HephaestusJson.error("Failed to run HephaestusToolsEvents.registry('" + category + "')", ex);
            }
        }
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        for (MaterialBuilder builder : MaterialBuilder.ALL.values()) {
            run("material", builder.id.toString(), () -> builder.generate(generator));
        }

        for (TierBuilder builder : TierBuilder.ALL.values()) {
            run("tier", builder.id.toString(), () -> builder.generate(generator));
        }

        for (TraitBuilder builder : TraitBuilder.ALL.values()) {
            run("trait", builder.id.toString(), () -> builder.generate(generator));
        }

        for (ToolTraitsBuilder builder : ToolTraitsBuilder.ALL.values()) {
            run("tool traits", builder.tool.toString(), () -> builder.generate(generator));
        }
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        for (MaterialBuilder builder : MaterialBuilder.ALL.values()) {
            run("material lang", builder.id.toString(), () -> builder.generateLang(event));
        }

        for (TierBuilder builder : TierBuilder.ALL.values()) {
            run("tier lang", builder.id.toString(), () -> builder.generateLang(event));
        }

        for (TraitBuilder builder : TraitBuilder.ALL.values()) {
            run("trait lang", builder.id.toString(), () -> builder.generateLang(event));
        }

        for (ModifierBuilder builder : ModifierBuilder.ALL.values()) {
            run("modifier lang", builder.id.toString(), () -> builder.generateLang(event));
        }
    }

    private static void run(String what, String id, Runnable action) {
        try {
            action.run();
        } catch (Exception ex) {
            HephaestusJson.error("Failed to generate Hephaestus Tools " + what + " '" + id + "'", ex);
        }
    }
}
