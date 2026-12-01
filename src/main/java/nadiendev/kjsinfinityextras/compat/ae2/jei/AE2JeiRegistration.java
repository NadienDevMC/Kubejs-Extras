package nadiendev.kjsinfinityextras.compat.ae2.jei;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.recipes.AERecipeTypes;
import appeng.recipes.entropy.EntropyRecipe;
import appeng.recipes.handlers.ChargerRecipe;
import appeng.recipes.handlers.InscriberRecipe;
import appeng.recipes.mattercannon.MatterCannonAmmo;
import appeng.recipes.transform.TransformRecipe;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

final class AE2JeiRegistration {
    static final RecipeType<RecipeHolder<InscriberRecipe>> INSCRIBER = RecipeType.createRecipeHolderType(KubeJSInfinityExtras.id("ae2_inscriber"));
    static final RecipeType<RecipeHolder<ChargerRecipe>> CHARGER = RecipeType.createRecipeHolderType(KubeJSInfinityExtras.id("ae2_charger"));
    static final RecipeType<RecipeHolder<TransformRecipe>> TRANSFORM = RecipeType.createRecipeHolderType(KubeJSInfinityExtras.id("ae2_transform"));
    static final RecipeType<RecipeHolder<EntropyRecipe>> ENTROPY = RecipeType.createRecipeHolderType(KubeJSInfinityExtras.id("ae2_entropy"));
    static final RecipeType<RecipeHolder<MatterCannonAmmo>> MATTER_CANNON = RecipeType.createRecipeHolderType(KubeJSInfinityExtras.id("ae2_matter_cannon_ammo"));

    private AE2JeiRegistration() {
    }

    static void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new InscriberCategory(gui),
                new ChargerCategory(gui),
                new TransformCategory(gui),
                new EntropyCategory(gui),
                new MatterCannonCategory(gui));
    }

    static void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            KubeJSInfinityExtras.LOGGER.warn("AE2 JEI: no client level, AE2 machine recipes are not shown");
            return;
        }

        RecipeManager recipes = level.getRecipeManager();
        add(registration, recipes, AERecipeTypes.INSCRIBER, INSCRIBER, InscriberCategory::isValid);
        add(registration, recipes, AERecipeTypes.CHARGER, CHARGER, ChargerCategory::isValid);
        add(registration, recipes, AERecipeTypes.TRANSFORM, TRANSFORM, TransformCategory::isValid);
        add(registration, recipes, AERecipeTypes.ENTROPY, ENTROPY, EntropyCategory::isValid);
        add(registration, recipes, AERecipeTypes.MATTER_CANNON_AMMO, MATTER_CANNON, MatterCannonCategory::isValid);
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(INSCRIBER, AEBlocks.INSCRIBER);
        registration.addRecipeCatalysts(CHARGER, AEBlocks.CHARGER, AEBlocks.CRANK);

        registration.addRecipeCatalysts(ENTROPY, AEItems.ENTROPY_MANIPULATOR);
        registration.addRecipeCatalysts(MATTER_CANNON, AEItems.MATTER_CANNON);
    }

    private static <I extends RecipeInput, R extends Recipe<I>> void add(IRecipeRegistration registration, RecipeManager recipes,
                                                                         net.minecraft.world.item.crafting.RecipeType<R> type,
                                                                         RecipeType<RecipeHolder<R>> jeiType, Predicate<R> valid) {
        List<RecipeHolder<R>> list = new ArrayList<>();
        try {
            for (RecipeHolder<R> holder : recipes.getAllRecipesFor(type)) {
                try {
                    if (valid.test(holder.value())) {
                        list.add(holder);
                    } else {
                        KubeJSInfinityExtras.LOGGER.debug("AE2 JEI: skipping recipe {} (nothing to show)", holder.id());
                    }
                } catch (Throwable ex) {
                    KubeJSInfinityExtras.LOGGER.warn("AE2 JEI: skipping broken recipe {}: {}", holder.id(), ex.toString());
                }
            }
            registration.addRecipes(jeiType, list);
        } catch (Throwable ex) {
            KubeJSInfinityExtras.LOGGER.error("AE2 JEI: failed to add {} recipes", jeiType.getUid(), ex);
        }
    }
}
