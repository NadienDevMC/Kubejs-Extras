package nadiendev.kjsinfinityextras.compat.excessiveutilities;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;

public class ExcessiveUtilitiesPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "excessive_utilities";

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(ExcessiveUtilitiesDataMaps.GROUP);
    }

    @Override
    public void initStartup() {
        ExcessiveUtilitiesDataMaps.postStartupEvents();
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        ExcessiveUtilitiesDataMaps.generateData(generator);
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        EuComponents.register(registry);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace ns = registry.namespace(MOD_ID);
        ns.register("crusher", ExcessiveUtilitiesSchemas.CRUSHER);
        ns.register("enchanter", ExcessiveUtilitiesSchemas.ENCHANTER);
        ns.register("resonator", ExcessiveUtilitiesSchemas.RESONATOR);
        ns.register("qed", ExcessiveUtilitiesSchemas.QED);
        ns.register("world_interaction_item", ExcessiveUtilitiesSchemas.WORLD_INTERACTION_ITEM);
        ns.register("world_interaction_fluid", ExcessiveUtilitiesSchemas.WORLD_INTERACTION_FLUID);
        ns.register("single_item_fuel", ExcessiveUtilitiesSchemas.SINGLE_ITEM_FUEL);
        ns.register("item_and_fluid_fuel", ExcessiveUtilitiesSchemas.ITEM_AND_FLUID_FUEL);
        ns.register("magmatic_fuel", ExcessiveUtilitiesSchemas.MAGMATIC_FUEL);
        ns.register("shaped_unstable", ExcessiveUtilitiesSchemas.SHAPED_UNSTABLE);
        ns.register("shaped_division", ExcessiveUtilitiesSchemas.SHAPED_DIVISION);
        ns.register("keep_paintbrush", ExcessiveUtilitiesSchemas.SHAPED_SPECIAL);
        ns.register("damage_glass_cutter", ExcessiveUtilitiesSchemas.SHAPED_SPECIAL);
        ns.register("snow_globe", ExcessiveUtilitiesSchemas.SHAPED_SPECIAL);
    }
}
