package nadiendev.kjsinfinityextras.compat.ae2.mixin;

import appeng.recipes.transform.TransformLogic;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemEntityTransformMixin extends Entity {
    protected ItemEntityTransformMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void kjsinfinityextras$transformInLava(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (level().isClientSide() || !source.is(DamageTypeTags.IS_FIRE)) {
            return;
        }

        try {
            FluidState fluid = level().getFluidState(blockPosition());

            if (!fluid.isEmpty() && TransformLogic.canTransformInFluid((ItemEntity) (Object) this, fluid)) {
                clearFire();
                cir.setReturnValue(false);
            }
        } catch (Exception ignored) {
        }
    }
}
