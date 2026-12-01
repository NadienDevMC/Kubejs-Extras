package nadiendev.kjsinfinityextras.compat.mekanismgenerators.mixin;

import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import nadiendev.kjsinfinityextras.compat.mekanismgenerators.recipe.ReactorFuels;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = Chemical.class, remap = false)
public abstract class ChemicalTooltipMixin {
    @Inject(method = "appendHoverText", at = @At("TAIL"))
    private void kjsinfinityextras$reactorFuelTooltip(ChemicalStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag, CallbackInfo ci) {
        try {
            ReactorFuels.appendTooltip((Chemical) (Object) this, tooltip);
        } catch (Exception ignored) {
        }
    }
}
