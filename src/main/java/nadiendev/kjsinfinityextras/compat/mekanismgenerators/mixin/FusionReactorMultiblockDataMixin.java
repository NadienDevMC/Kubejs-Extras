package nadiendev.kjsinfinityextras.compat.mekanismgenerators.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.generators.common.GeneratorTags;
import mekanism.generators.common.content.fusion.FusionReactorMultiblockData;
import nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe.FusionFuelRecipe;
import nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe.ReactorFuels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(value = FusionReactorMultiblockData.class, remap = false)
public abstract class FusionReactorMultiblockDataMixin {
    @Unique
    private static final String KUBEJSEXTRAS_INPUT_TANK =
        "Lmekanism/common/capabilities/chemical/VariableCapacityChemicalTank;input(Lmekanism/common/lib/multiblock/MultiblockData;Ljava/util/function/LongSupplier;Ljava/util/function/Predicate;Lmekanism/api/IContentsListener;)Lmekanism/api/chemical/IChemicalTank;";

    @Unique
    private double kjsinfinityextras$energyMultiplier = 1.0;

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = KUBEJSEXTRAS_INPUT_TANK, ordinal = 0), index = 2)
    private static Predicate<ChemicalStack> kjsinfinityextras$deuteriumValidator(Predicate<ChemicalStack> original) {
        return original.or(ReactorFuels::isFusionPairFirst);
    }

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = KUBEJSEXTRAS_INPUT_TANK, ordinal = 1), index = 2)
    private static Predicate<ChemicalStack> kjsinfinityextras$tritiumValidator(Predicate<ChemicalStack> original) {
        return original.or(ReactorFuels::isFusionPairSecond);
    }

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = KUBEJSEXTRAS_INPUT_TANK, ordinal = 2), index = 2)
    private static Predicate<ChemicalStack> kjsinfinityextras$fuelValidator(Predicate<ChemicalStack> original) {
        return original.or(ReactorFuels::acceptsFusionFuel);
    }

    @Inject(method = "injectFuel", at = @At("HEAD"), cancellable = true)
    private void kjsinfinityextras$injectFuel(CallbackInfo ci) {
        FusionReactorMultiblockData self = (FusionReactorMultiblockData) (Object) this;
        ChemicalStack first = self.deuteriumTank.getStack();
        ChemicalStack second = self.tritiumTank.getStack();
        ChemicalStack inFuelTank = self.fuelTank.getStack();
        FusionFuelRecipe pair = ReactorFuels.fusionPair(first, second);

        if (pair != null) {
            ci.cancel();
            ChemicalStack fuel = pair.fuel();

            if (!inFuelTank.isEmpty() && !inFuelTank.is(fuel.getChemicalHolder())) {
                return;
            }

            long amountToInject = Math.min(self.fuelTank.getNeeded(), Math.min(2L * Math.min(first.getAmount(), second.getAmount()), self.getInjectionRate()));
            amountToInject -= amountToInject % 2L;
            long half = amountToInject / 2L;

            if (half <= 0L) {
                return;
            }

            self.deuteriumTank.shrinkStack(half, Action.EXECUTE);
            self.tritiumTank.shrinkStack(half, Action.EXECUTE);
            ReactorFuels.fusionInjecting = true;

            try {
                self.fuelTank.insert(fuel.copyWithAmount(amountToInject), Action.EXECUTE, AutomationType.INTERNAL);
            } finally {
                ReactorFuels.fusionInjecting = false;
            }

            return;
        }

        boolean vanillaFirst = first.isEmpty() || first.is(GeneratorTags.Chemicals.DEUTERIUM);
        boolean vanillaSecond = second.isEmpty() || second.is(GeneratorTags.Chemicals.TRITIUM);
        boolean vanillaFuelTank = inFuelTank.isEmpty() || inFuelTank.is(GeneratorTags.Chemicals.FUSION_FUEL);

        if (!vanillaFirst || !vanillaSecond || !vanillaFuelTank) {
            ci.cancel();
        }
    }

    @Inject(method = "burnFuel", at = @At("HEAD"))
    private void kjsinfinityextras$captureFuel(CallbackInfoReturnable<Long> cir) {
        FusionReactorMultiblockData self = (FusionReactorMultiblockData) (Object) this;
        FusionFuelRecipe recipe = ReactorFuels.fusion(self.fuelTank.getStack());
        kjsinfinityextras$energyMultiplier = recipe == null ? 1.0 : recipe.energy();
    }

    @ModifyExpressionValue(method = "burnFuel", at = @At(value = "INVOKE", target = "Lmekanism/common/config/value/CachedLongValue;get()J"))
    private long kjsinfinityextras$energy(long energyPerFuel) {
        double multiplier = kjsinfinityextras$energyMultiplier;

        if (multiplier == 1.0) {
            return energyPerFuel;
        }

        double scaled = energyPerFuel * multiplier;
        return scaled >= Long.MAX_VALUE ? Long.MAX_VALUE : Math.max(0L, (long) scaled);
    }
}
