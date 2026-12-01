package nadiendev.kjsinfinityextras.compat.create.mixin;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import nadiendev.kjsinfinityextras.compat.create.BasinHeat;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BasinBlockEntity.class, remap = false)
public abstract class BasinBlockEntityMixin {
    @Inject(method = "getHeatLevelOf", at = @At("HEAD"), cancellable = true)
    private static void kjsinfinityextras$scriptHeat(BlockState state, CallbackInfoReturnable<HeatLevel> cir) {
        HeatLevel level = BasinHeat.scriptHeat(state);

        if (level != null) {
            cir.setReturnValue(level);
        }
    }
}
