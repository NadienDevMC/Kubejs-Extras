package nadiendev.kjsinfinityextras.compat.ae2;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

public class AE2Plugin implements KubeJSPlugin {
    public static final String MOD_ID = "ae2";

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(AE2Events.GROUP);
    }

    @Override
    public void init() {
        AE2Meteorite.registerListeners();
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        AE2Meteorite.generateData(generator);
    }

    @Override
    public void initStartup() {
        for (String category : AE2RegistryKubeEvent.CATEGORIES) {
            try {
                AE2Events.REGISTRY.post(ScriptType.STARTUP, category, new AE2RegistryKubeEvent(category));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run AE2Events.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void afterInit() {
        StorageCellItemBuilder.registerUpgrades();
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.ITEM, reg -> {
            reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "storage_cell"), StorageCellItemBuilder.class, StorageCellItemBuilder::new);
            reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "storage_component"), StorageComponentItemBuilder.class, StorageComponentItemBuilder::new);
            reg.add(ResourceLocation.fromNamespaceAndPath(MOD_ID, "spatial_cell"), SpatialCellItemBuilder.class, SpatialCellItemBuilder::new);
        });
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        registry.register(InscriberIngredientsComponent.TYPE);
        registry.register(JsonObjectComponent.TYPE);
        registry.register(ItemIdComponent.TYPE);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        RecipeNamespace ns = registry.namespace(MOD_ID);
        ns.register("inscriber", AE2Schemas.INSCRIBER);
        ns.register("charger", AE2Schemas.CHARGER);
        ns.register("transform", AE2Schemas.TRANSFORM);
        ns.register("entropy", AE2Schemas.ENTROPY);
        ns.register("matter_cannon", AE2Schemas.MATTER_CANNON);
        ns.register("quartz_cutting", AE2Schemas.QUARTZ_CUTTING);
        ns.register("storage_cell_upgrade", AE2Schemas.STORAGE_CELL_UPGRADE);
        ns.register("storage_cell_disassembly", AE2Schemas.STORAGE_CELL_DISASSEMBLY);
        ns.register("crafting_unit_transform", AE2Schemas.CRAFTING_UNIT_TRANSFORM);
    }
}
