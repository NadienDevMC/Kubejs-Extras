package nadiendev.kjsinfinityextras.compat.mekanismgenerators.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.registration.impl.DeferredChemical;
import mekanism.generators.common.content.fission.FissionReactorMultiblockData;
import nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe.FissionFuelRecipe;
import nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe.ReactorFuels;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(value = FissionReactorMultiblockData.class, remap = false)
public abstract class FissionReactorMultiblockDataMixin {
    @Unique
    private FissionFuelRecipe kjsinfinityextras$burning;
    @Unique
    private double kjsinfinityextras$partialWaste;

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE",
        target = "Lmekanism/common/capabilities/chemical/VariableCapacityChemicalTank;input(Lmekanism/common/lib/multiblock/MultiblockData;Ljava/util/function/LongSupplier;Ljava/util/function/Predicate;Lmekanism/api/chemical/attribute/ChemicalAttributeValidator;Lmekanism/api/IContentsListener;)Lmekanism/api/chemical/IChemicalTank;"),
        index = 2)
    private static Predicate<ChemicalStack> kjsinfinityextras$fuelValidator(Predicate<ChemicalStack> original) {
        return original.or(ReactorFuels::isFissionFuel);
    }

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE",
        target = "Lmekanism/common/capabilities/chemical/VariableCapacityChemicalTank;output(Lmekanism/common/lib/multiblock/MultiblockData;Ljava/util/function/LongSupplier;Ljava/util/function/Predicate;Lmekanism/api/chemical/attribute/ChemicalAttributeValidator;Lmekanism/api/IContentsListener;)Lmekanism/api/chemical/IChemicalTank;"),
        index = 2)
    private static Predicate<ChemicalStack> kjsinfinityextras$wasteValidator(Predicate<ChemicalStack> original) {
        return original.or(ReactorFuels::isFissionWaste);
    }

    @Inject(method = "burnFuel", at = @At("HEAD"))
    private void kjsinfinityextras$captureFuel(Level level, CallbackInfo ci) {
        FissionReactorMultiblockData self = (FissionReactorMultiblockData) (Object) this;
        kjsinfinityextras$burning = ReactorFuels.fission(self.fuelTank.getStack());
    }

    @ModifyArg(method = "burnFuel", at = @At(value = "INVOKE", target = "Lmekanism/common/capabilities/heat/VariableHeatCapacitor;handleHeat(D)V"))
    private double kjsinfinityextras$heat(double heat) {
        FissionFuelRecipe recipe = kjsinfinityextras$burning;

        if (recipe == null || recipe.heat().isEmpty()) {
            return heat;
        }

        double base = FissionFuelRecipe.defaultHeat();
        return base <= 0.0 ? heat : heat / base * recipe.heatPerMb();
    }

    @WrapOperation(method = "burnFuel", at = @At(value = "INVOKE", target = "Lmekanism/common/registration/impl/DeferredChemical;asStack(J)Lmekanism/api/chemical/ChemicalStack;"))
    private ChemicalStack kjsinfinityextras$waste(DeferredChemical<?> chemical, long amount, Operation<ChemicalStack> original) {
        FissionFuelRecipe recipe = kjsinfinityextras$burning;

        if (recipe == null) {
            return original.call(chemical, amount);
        }

        double exact = amount * recipe.wasteRatio() + kjsinfinityextras$partialWaste;
        long whole = (long) Math.floor(exact);
        kjsinfinityextras$partialWaste = exact - whole;
        return whole <= 0L ? ChemicalStack.EMPTY : recipe.output().copyWithAmount(whole);
    }
}
