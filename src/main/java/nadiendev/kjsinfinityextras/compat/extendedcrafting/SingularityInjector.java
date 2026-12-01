package nadiendev.kjsinfinityextras.compat.extendedcrafting;

import com.blakebr0.cucumber.event.RecipeManagerLoadingEvent;
import com.blakebr0.extendedcrafting.crafting.recipe.UltimateSingularityRecipe;
import com.blakebr0.extendedcrafting.singularity.Singularity;
import com.blakebr0.extendedcrafting.singularity.SingularityRegistry;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.reflect.Field;
import java.util.Map;

final class SingularityInjector {
    private static Field singularitiesField;

    private SingularityInjector() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, RecipeManagerLoadingEvent.class, SingularityInjector::onRecipesLoading);
    }

    private static void onRecipesLoading(RecipeManagerLoadingEvent event) {
        if (SingularityBuilder.ALL.isEmpty()) {
            return;
        }

        Map<ResourceLocation, Singularity> singularities = singularities();

        if (singularities == null) {
            return;
        }

        int added = 0;

        for (SingularityBuilder builder : SingularityBuilder.ALL) {
            try {
                Singularity singularity = builder.build();
                singularities.put(singularity.getId(), singularity);

                var recipe = builder.buildRecipe(singularity);

                if (recipe != null) {
                    event.addRecipe(recipe);
                }

                added++;
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Failed to add script singularity '{}'", builder.id, ex);
            }
        }

        UltimateSingularityRecipe.invalidate();
        KubeJSInfinityExtras.LOGGER.info("Added {} singularity type(s) from KubeJS scripts", added);
    }

    @SuppressWarnings("unchecked")
    private static Map<ResourceLocation, Singularity> singularities() {
        try {
            if (singularitiesField == null) {
                singularitiesField = SingularityRegistry.class.getDeclaredField("singularities");
                singularitiesField.setAccessible(true);
            }

            return (Map<ResourceLocation, Singularity>) singularitiesField.get(SingularityRegistry.getInstance());
        } catch (ReflectiveOperationException ex) {
            KubeJSInfinityExtras.LOGGER.error("Could not access Extended Crafting's singularity list", ex);
            return null;
        }
    }
}
