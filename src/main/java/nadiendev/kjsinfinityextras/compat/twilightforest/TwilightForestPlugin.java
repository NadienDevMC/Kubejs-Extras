package nadiendev.kjsinfinityextras.compat.twilightforest;

import com.google.gson.JsonElement;
import dev.latvian.mods.kubejs.core.RecipeManagerKJS;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.RecipesKubeEvent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import nadiendev.kjsinfinityextras.compat.OwnedRecipeNamespace;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Map;

public class TwilightForestPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "twilightforest";

    @Override
    public void init() {
        NeoForge.EVENT_BUS.addListener(PortalActivators::onTagsUpdated);
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(TwilightForestDataMaps.GROUP);
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        TwilightForestDataMaps.generateData(generator);
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        TfComponents.register(registry);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        OwnedRecipeNamespace ns = OwnedRecipeNamespace.install(registry, MOD_ID);
        ns.own("uncrafting", TwilightForestSchemas.UNCRAFTING);
        ns.own("drying", TwilightForestSchemas.DRYING);
        ns.own("no_template_smithing", TwilightForestSchemas.NO_TEMPLATE_SMITHING);
        ns.own("scepter_repair", TwilightForestSchemas.SCEPTER_REPAIR);
        ns.own("travellers_gear_modifier_shaped_recipe", TwilightForestSchemas.TRAVELLERS_MODIFIER_SHAPED);
        ns.own("travellers_gear_modifier_shapeless_recipe", TwilightForestSchemas.TRAVELLERS_MODIFIER_SHAPELESS);

        for (String special : new String[]{"casket_repair_recipe", "emperors_cloth_recipe", "essence_repair_recipe", "magic_map_cloning_recipe",
            "maze_map_cloning_recipe", "moonworm_queen_repair_recipe", "travellers_vest_gloves_merge_recipe"}) {
            ns.own(special, TwilightForestSchemas.SPECIAL);
        }

        ns.own("portal_activator", TwilightForestSchemas.PORTAL_ACTIVATOR);
    }

    @Override
    public void beforeRecipeLoading(RecipesKubeEvent event, RecipeManagerKJS manager, Map<ResourceLocation, JsonElement> recipeJsons) {
        PortalActivators.clear();
    }
}
