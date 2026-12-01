package nadiendev.kjsinfinityextras.compat.ae2.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

@JeiPlugin
public class AE2JeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = KubeJSInfinityExtras.id("ae2_jei");

    private static boolean ae2Loaded() {
        ModList mods = ModList.get();
        return mods.isLoaded("ae2") && !mods.isLoaded("ae2usefulutilities") && !mods.isLoaded("ae2jeiintegration");
    }

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        if (ae2Loaded()) {
            AE2JeiRegistration.registerCategories(registration);
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (ae2Loaded()) {
            AE2JeiRegistration.registerRecipes(registration);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (ae2Loaded()) {
            AE2JeiRegistration.registerCatalysts(registration);
        }
    }
}
