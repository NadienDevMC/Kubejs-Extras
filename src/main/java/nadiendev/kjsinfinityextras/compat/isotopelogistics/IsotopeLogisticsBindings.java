package nadiendev.kjsinfinityextras.compat.isotopelogistics;

import com.nuclearmekanism.nuclearentangloporter.content.NuclearEntangloporterDataComponents;
import com.nuclearmekanism.nuclearentangloporter.content.NuclearEntangloporterItems;
import com.nuclearmekanism.nuclearentangloporter.content.chemical.RadioisotopeCapsules;
import dev.latvian.mods.rhino.Context;
import mekanism.api.chemical.ChemicalStack;
import nadiendev.kjsinfinityextras.compat.mekanismcommon.MekanismChemicalParsing;
import net.minecraft.world.item.ItemStack;

public final class IsotopeLogisticsBindings {
    private IsotopeLogisticsBindings() {
    }

    public static long capsuleCapacity() {
        return RadioisotopeCapsules.CAPACITY;
    }

    public static ItemStack capsule(Context cx, Object chemical) {
        return capsule(cx, chemical, false);
    }

    public static ItemStack capsule(Context cx, Object chemical, boolean phaseLocked) {
        ChemicalStack stack = MekanismChemicalParsing.stack(cx, chemical);

        if (stack.isEmpty()) {
            throw new IllegalArgumentException("IsotopeLogistics.capsule: empty chemical " + chemical);
        }

        if (stack.getAmount() != RadioisotopeCapsules.CAPACITY) {
            stack = stack.copyWithAmount(RadioisotopeCapsules.CAPACITY);
        }

        ItemStack capsule = (phaseLocked ? NuclearEntangloporterItems.PHASE_LOCKED_RADIOISOTOPE_CAPSULE : NuclearEntangloporterItems.ACTIVE_RADIOISOTOPE_CAPSULE).asStack();
        capsule.set(NuclearEntangloporterDataComponents.CAPSULE_CONTENTS.value(), stack);
        capsule.set(NuclearEntangloporterDataComponents.CAPSULE_PHASE_LOCKED.value(), phaseLocked);
        return capsule;
    }

    public static ChemicalStack contents(ItemStack capsule) {
        return RadioisotopeCapsules.contents(capsule);
    }

    public static double radiation(ItemStack capsule) {
        return RadioisotopeCapsules.radiation(capsule);
    }

    public static boolean isActive(ItemStack capsule) {
        return RadioisotopeCapsules.isActive(capsule);
    }

    public static boolean isPhaseLocked(ItemStack capsule) {
        return RadioisotopeCapsules.isPhaseLocked(capsule);
    }
}
