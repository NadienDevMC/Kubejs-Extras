package nadiendev.kjsinfinityextras.compat.mekanismgenerators.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

@JeiPlugin
public class MekanismReactorsJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = KubeJSInfinityExtras.id("mekanism_reactors");

    private static boolean enabled() {
        return ModList.get().isLoaded("mekanismgenerators");
    }

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        if (enabled()) {
            MekanismReactorsJei.registerCategories(registration);
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (enabled()) {
            MekanismReactorsJei.registerRecipes(registration);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (enabled()) {
            MekanismReactorsJei.registerRecipeCatalysts(registration);
        }
    }
}
