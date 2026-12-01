package nadiendev.kjsinfinityextras.compat.mekmm;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.mekanismcommon.MekanismChemicalComponents;

public class MoreMachinePlugin implements KubeJSPlugin {
    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(MoreMachineDataMaps.GROUP);
    }

    @Override
    public void initStartup() {
        try {
            MoreMachineDataMaps.postStartupEvents();
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Failed to run MekmmEvents.registry startup scripts", ex);
        }
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        MoreMachineDataMaps.generateData(generator);
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        MekanismChemicalComponents.register(registry);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace ns = registry.namespace("mekmm");
        ns.register("planting", MoreMachineSchemas.PLANTING);
        ns.register("recycler", MoreMachineSchemas.RECYCLER);
        ns.register("stamper", MoreMachineSchemas.STAMPER);
        ns.register("lathe", MoreMachineSchemas.ITEM_TO_ITEM);
        ns.register("rolling_mill", MoreMachineSchemas.ITEM_TO_ITEM);
        ns.register("pressing", MoreMachineSchemas.PRESSING);
    }
}
