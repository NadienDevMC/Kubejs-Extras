package nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe;

import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import nadiendev.kjsinfinityextras.KubeJSInfinityExtras;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ReactorFuels {
    private record Snapshot(
        Map<Chemical, FissionFuelRecipe> fission,
        Set<Chemical> fissionWaste,
        Map<Chemical, FusionFuelRecipe> fusionByFuel,
        Set<Chemical> fusionDirect,
        Set<Chemical> fusionPairResult,
        Map<Chemical, Map<Chemical, FusionFuelRecipe>> fusionPairs,
        Set<Chemical> fusionSecond
    ) {
        static final Snapshot EMPTY = new Snapshot(Map.of(), Set.of(), Map.of(), Set.of(), Set.of(), Map.of(), Set.of());
    }

    private static volatile Snapshot snapshot = Snapshot.EMPTY;

    public static boolean fusionInjecting;

    private ReactorFuels() {
    }

    public static void clear() {
        snapshot = Snapshot.EMPTY;
    }

    public static void rebuild(RecipeManager manager) {
        try {
            Map<Chemical, FissionFuelRecipe> fission = new HashMap<>();
            Set<Chemical> waste = new HashSet<>();

            for (RecipeHolder<FissionFuelRecipe> holder : manager.getAllRecipesFor(ReactorRecipeTypes.FISSION_TYPE.get())) {
                FissionFuelRecipe recipe = holder.value();

                for (Holder<Chemical> chemical : recipe.input().ingredient().getChemicalHolders()) {
                    fission.put(chemical.value(), recipe);
                }

                if (!recipe.output().isEmpty()) {
                    waste.add(recipe.output().getChemical());
                }
            }

            Map<Chemical, FusionFuelRecipe> byFuel = new HashMap<>();
            Set<Chemical> direct = new HashSet<>();
            Set<Chemical> pairResult = new HashSet<>();
            Map<Chemical, Map<Chemical, FusionFuelRecipe>> pairs = new HashMap<>();
            Set<Chemical> second = new HashSet<>();

            for (RecipeHolder<FusionFuelRecipe> holder : manager.getAllRecipesFor(ReactorRecipeTypes.FUSION_TYPE.get())) {
                FusionFuelRecipe recipe = holder.value();
                Chemical fuel = recipe.fuel().getChemical();
                byFuel.put(fuel, recipe);

                if (recipe.hasSecondFuel()) {
                    Chemical secondFuel = recipe.secondFuel().getChemical();
                    pairResult.add(fuel);
                    second.add(secondFuel);
                    pairs.computeIfAbsent(fuel, k -> new HashMap<>()).put(secondFuel, recipe);
                } else {
                    direct.add(fuel);
                }
            }

            snapshot = new Snapshot(Map.copyOf(fission), Set.copyOf(waste), Map.copyOf(byFuel), Set.copyOf(direct),
                Set.copyOf(pairResult), Map.copyOf(pairs), Set.copyOf(second));
        } catch (Exception ex) {
            KubeJSInfinityExtras.LOGGER.error("Could not index the Mekanism Generators reactor fuel recipes", ex);
            snapshot = Snapshot.EMPTY;
        }
    }

    @Nullable
    public static FissionFuelRecipe fission(ChemicalStack stack) {
        return stack.isEmpty() ? null : snapshot.fission.get(stack.getChemical());
    }

    public static boolean isFissionFuel(ChemicalStack stack) {
        return fission(stack) != null;
    }

    public static boolean isFissionWaste(ChemicalStack stack) {
        return !stack.isEmpty() && snapshot.fissionWaste.contains(stack.getChemical());
    }

    @Nullable
    public static FusionFuelRecipe fusion(ChemicalStack stack) {
        return stack.isEmpty() ? null : snapshot.fusionByFuel.get(stack.getChemical());
    }

    public static boolean acceptsFusionFuel(ChemicalStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        Chemical chemical = stack.getChemical();
        Snapshot s = snapshot;
        return s.fusionDirect.contains(chemical) || (fusionInjecting && s.fusionPairResult.contains(chemical));
    }

    public static boolean isFusionPairFirst(ChemicalStack stack) {
        return !stack.isEmpty() && snapshot.fusionPairs.containsKey(stack.getChemical());
    }

    public static boolean isFusionPairSecond(ChemicalStack stack) {
        return !stack.isEmpty() && snapshot.fusionSecond.contains(stack.getChemical());
    }

    public static void appendTooltip(Chemical chemical, List<Component> tooltip) {
        Snapshot s = snapshot;
        ChatFormatting gray = ChatFormatting.GRAY;
        ChatFormatting blue = ChatFormatting.AQUA;

        FusionFuelRecipe fusion = s.fusionByFuel.get(chemical);

        if (fusion != null) {
            tooltip.add(Component.translatable("tooltip.kjsinfinityextras.fusion_fuel").withStyle(gray));
            tooltip.add(Component.translatable("tooltip.kjsinfinityextras.fusion_fuel.energy",
                Component.literal(format(fusion.energy())).withStyle(blue)).withStyle(gray));

            if (fusion.hasSecondFuel()) {
                tooltip.add(Component.translatable("tooltip.kjsinfinityextras.fusion_fuel.pair",
                    fusion.secondFuel().getChemical().getTextComponent().copy().withStyle(blue)).withStyle(gray));
            }
        }

        if (s.fusionSecond.contains(chemical)) {
            for (Map.Entry<Chemical, Map<Chemical, FusionFuelRecipe>> entry : s.fusionPairs.entrySet()) {
                if (entry.getValue().containsKey(chemical)) {
                    tooltip.add(Component.translatable("tooltip.kjsinfinityextras.fusion_fuel.second",
                        entry.getKey().getTextComponent().copy().withStyle(blue)).withStyle(gray));
                }
            }
        }

        FissionFuelRecipe fission = s.fission.get(chemical);

        if (fission != null) {
            tooltip.add(Component.translatable("tooltip.kjsinfinityextras.fission_fuel").withStyle(gray));
            tooltip.add(Component.translatable("tooltip.kjsinfinityextras.fission_fuel.heat",
                Component.literal(format(fission.heatPerMb())).withStyle(blue)).withStyle(gray));

            if (!fission.output().isEmpty()) {
                tooltip.add(Component.translatable("tooltip.kjsinfinityextras.fission_fuel.waste",
                    Component.literal(format(fission.wasteRatio())).withStyle(blue),
                    fission.output().getChemical().getTextComponent().copy().withStyle(blue)).withStyle(gray));
            }
        }
    }

    private static String format(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.format(Locale.ROOT, "%.2f", value);
    }

    @Nullable
    public static FusionFuelRecipe fusionPair(ChemicalStack first, ChemicalStack second) {
        if (first.isEmpty() || second.isEmpty()) {
            return null;
        }

        Map<Chemical, FusionFuelRecipe> bySecond = snapshot.fusionPairs.get(first.getChemical());
        return bySecond == null ? null : bySecond.get(second.getChemical());
    }
}
