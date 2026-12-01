package nadiendev.kjsinfinityextras.compat.ae2.mixin;

import appeng.worldgen.meteorite.MeteoriteBlockPutter;
import appeng.worldgen.meteorite.MeteoritePlacer;
import nadiendev.kjsinfinityextras.compat.ae2.AE2Meteorite;
import nadiendev.kjsinfinityextras.compat.ae2.AE2MeteoriteKubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MeteoritePlacer.class, remap = false)
public abstract class MeteoritePlacerMixin {
    @Shadow
    @Final
    private boolean placeCrater;

    @Shadow
    @Final
    private boolean craterLake;

    @Shadow
    @Final
    private BlockState skyStone;

    @Redirect(method = "place()V", at = @At(value = "FIELD", target = "Lappeng/worldgen/meteorite/MeteoritePlacer;placeCrater:Z", opcode = Opcodes.GETFIELD))
    private boolean kjsinfinityextras$placeCrater(MeteoritePlacer self) {
        AE2MeteoriteKubeEvent settings = AE2Meteorite.settings();
        return placeCrater && (settings == null || settings.crater());
    }

    @Redirect(method = "place()V", at = @At(value = "FIELD", target = "Lappeng/worldgen/meteorite/MeteoritePlacer;craterLake:Z", opcode = Opcodes.GETFIELD))
    private boolean kjsinfinityextras$craterLake(MeteoritePlacer self) {
        AE2MeteoriteKubeEvent settings = AE2Meteorite.settings();
        return craterLake && (settings == null || settings.crater());
    }

    @Inject(method = "placeChest", at = @At("HEAD"), cancellable = true)
    private void kjsinfinityextras$placeChest(CallbackInfo ci) {
        AE2MeteoriteKubeEvent settings = AE2Meteorite.settings();

        if (settings != null && !settings.mysterious()) {
            ci.cancel();
        }
    }

    @Redirect(method = "placeMeteoriteSkyStone", at = @At(value = "INVOKE",
        target = "Lappeng/worldgen/meteorite/MeteoriteBlockPutter;put(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean kjsinfinityextras$putSkyStone(MeteoriteBlockPutter putter, LevelAccessor level, BlockPos pos, BlockState state) {
        AE2MeteoriteKubeEvent settings = AE2Meteorite.settings();

        if (settings != null && state != skyStone) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());

            if ("ae2".equals(id.getNamespace())) {
                String path = id.getPath();

                if (!settings.budding() && (path.endsWith("_quartz_bud") || path.equals("quartz_cluster"))) {
                    return false;
                }

                if ((!settings.budding() && path.endsWith("_budding_quartz")) || (!settings.quartzBlock() && path.equals("quartz_block"))) {
                    return putter.put(level, pos, skyStone);
                }
            }
        }

        return putter.put(level, pos, state);
    }
}
