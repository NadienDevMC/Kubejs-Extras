package nadiendev.kjsinfinityextras.compat.botanypotsmystical;

import com.google.gson.JsonElement;
import dev.latvian.mods.kubejs.core.RecipeManagerKJS;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipesKubeEvent;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.script.ScriptType;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public class BotanyPotsMysticalPlugin implements KubeJSPlugin {
    public static final String MOD_ID = "botanypotsmystical";

    public static final RecipeKey<String> CROP_ID = StringComponent.ID.key("crop_id", ComponentRole.OTHER).functionNames("crop_id", "crop");
    public static final RecipeSchema MYSTICAL_CROP = new RecipeSchema(CROP_ID).uniqueId(CROP_ID);

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(BotanyPotsMysticalEvents.GROUP);
    }

    @Override
    public void initStartup() {
        for (String category : MysticalConfigKubeEvent.CATEGORIES) {
            try {
                BotanyPotsMysticalEvents.REGISTRY.post(ScriptType.STARTUP, category, new MysticalConfigKubeEvent(category));
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to run BotanyPotsMysticalEvents.registry('{}')", category, ex);
            }
        }
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        registry.namespace(MOD_ID).register("mystical_crop", MYSTICAL_CROP);
    }

    @Override
    public void beforeRecipeLoading(RecipesKubeEvent event, RecipeManagerKJS manager, Map<ResourceLocation, JsonElement> recipeJsons) {
        MysticalConfigKubeEvent.apply();
    }
}
