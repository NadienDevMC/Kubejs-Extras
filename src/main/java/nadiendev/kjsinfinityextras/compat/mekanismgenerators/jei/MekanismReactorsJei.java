package nadiendev.kjsinfinityextras.compat.mekanismgenerators.jei;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mekanism.client.recipe_viewer.jei.RecipeRegistryHelper;
import mekanism.generators.client.recipe_viewer.GeneratorsRVRecipeType;
import mekanism.generators.client.recipe_viewer.recipe.FissionRecipeViewerRecipe;
import mekanism.generators.common.registries.GeneratorsChemicals;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe.FissionFuelRecipe;
import nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe.FusionFuelRecipe;
import nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe.ReactorRecipeTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.List;

final class MekanismReactorsJei {
    static final ResourceLocation FUSION_CONTROLLER = ResourceLocation.fromNamespaceAndPath("mekanismgenerators", "fusion_reactor_controller");

    private MekanismReactorsJei() {
    }

    static ItemStack fusionController() {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(FUSION_CONTROLLER));
        return stack.isEmpty() ? new ItemStack(Items.BARRIER) : stack;
    }

    private static boolean mekanismJei() {
        return MekanismJEI.shouldLoad();
    }

    static void registerCategories(IRecipeCategoryRegistration registration) {
        if (mekanismJei()) {
            registration.addRecipeCategories(new FusionFuelCategory(registration.getJeiHelpers().getGuiHelper()));
        }
    }

    static void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (mekanismJei()) {
            registration.addRecipeCatalyst(fusionController(), FusionFuelCategory.TYPE);
        }
    }

    static void registerRecipes(IRecipeRegistration registration) {
        if (!mekanismJei()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        RecipeManager manager = mc.level == null ? null : mc.level.getRecipeManager();

        try {
            registration.addRecipes(FusionFuelCategory.TYPE, fusionDisplays(manager));
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Could not add the fusion reactor fuels to JEI", ex);
        }

        if (manager != null) {
            try {
                List<FissionRecipeViewerRecipe> fission = fissionDisplays(manager);

                if (!fission.isEmpty()) {
                    RecipeRegistryHelper.register(registration, GeneratorsRVRecipeType.FISSION, fission);
                }
            } catch (Exception ex) {
                KubeJSInfinityExtras.LOGGER.error("Could not add the script fission reactor fuels to JEI", ex);
            }
        }
    }

    private static List<FissionRecipeViewerRecipe> fissionDisplays(RecipeManager manager) {
        List<RecipeHolder<FissionFuelRecipe>> recipes = manager.getAllRecipesFor(ReactorRecipeTypes.FISSION_TYPE.get());
        List<FissionRecipeViewerRecipe> displays = new ArrayList<>();

        if (recipes.isEmpty()) {
            return displays;
        }

        List<FissionRecipeViewerRecipe> templates = FissionRecipeViewerRecipe.getFissionRecipes();
        double baseHeat = FissionFuelRecipe.defaultHeat();

        for (RecipeHolder<FissionFuelRecipe> holder : recipes) {
            FissionFuelRecipe recipe = holder.value();
            double scale = baseHeat <= 0.0 ? 1.0 : recipe.heatPerMb() * recipe.input().amount() / baseHeat;

            for (FissionRecipeViewerRecipe template : templates) {
                ChemicalStackIngredient inputCoolant = template.inputCoolant();

                if (inputCoolant != null) {
                    inputCoolant = ChemicalStackIngredient.of(inputCoolant.ingredient(), scaled(inputCoolant.amount(), scale));
                }

                ChemicalStack outputCoolant = template.outputCoolant().copyWithAmount(scaled(template.outputCoolant().getAmount(), scale));
                ResourceLocation id = KubeJSInfinityExtras.id("fission/" + holder.id().getNamespace() + "/" + holder.id().getPath()
                    + "/" + template.id().getNamespace() + "/" + template.id().getPath());
                displays.add(new FissionRecipeViewerRecipe(id, inputCoolant, recipe.input(), outputCoolant, recipe.output()));
            }
        }

        return displays;
    }

    private static long scaled(long amount, double scale) {
        return Math.max(1L, Math.round(amount * scale));
    }

    private static List<FusionFuelCategory.Display> fusionDisplays(RecipeManager manager) {
        List<FusionFuelCategory.Display> displays = new ArrayList<>();

        displays.add(new FusionFuelCategory.Display(
            ResourceLocation.fromNamespaceAndPath("mekanismgenerators", "fusion_fuel"),
            GeneratorsChemicals.DEUTERIUM.asStack(1000L),
            GeneratorsChemicals.TRITIUM.asStack(1000L),
            GeneratorsChemicals.FUSION_FUEL.asStack(1000L),
            1.0
        ));

        if (manager == null) {
            return displays;
        }

        for (RecipeHolder<FusionFuelRecipe> holder : manager.getAllRecipesFor(ReactorRecipeTypes.FUSION_TYPE.get())) {
            FusionFuelRecipe recipe = holder.value();
            ChemicalStack fuel = recipe.fuel().copyWithAmount(1000L);
            ChemicalStack second = recipe.hasSecondFuel() ? recipe.secondFuel().copyWithAmount(1000L) : ChemicalStack.EMPTY;
            displays.add(new FusionFuelCategory.Display(holder.id(), recipe.hasSecondFuel() ? fuel : ChemicalStack.EMPTY, second, fuel, recipe.energy()));
        }

        return displays;
    }
}
