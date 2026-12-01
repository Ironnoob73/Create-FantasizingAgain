package dev.hail.create_fantasizing.mixin;

import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackPaver;
import dev.hail.create_fantasizing.block.sturdy_girder.SturdyGirderBlock;
import dev.hail.create_fantasizing.block.sturdy_girder.SturdyGirderPavement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

/**
 * By Deepseek V4.1 Flash 1017:
 * <p>
 * Fallback layer for the Sturdy Girder pavement. The pavement is normally
 * handled before Create reaches this class (see {@code TrackPlacementMixin}),
 * but that entry point can itself be redirected by another mod. These
 * injections make sure Create's own paver still applies the wall-like rules
 * for Sturdy Girders whenever it is reached, regardless of which internal
 * call another mod has replaced.
 */
@Mixin(TrackPaver.class)
public abstract class TrackPaverMixin {

    @Inject(method = "paveStraight", at = @At("HEAD"), cancellable = true)
    private static void cfa$paveSturdyGirderStraight(Level level, BlockPos startPos, Vec3 direction, int extent,
                                                    Block block, boolean simulate, Set<BlockPos> visited,
                                                    CallbackInfoReturnable<Integer> cir) {
        if (block instanceof SturdyGirderBlock)
            cir.setReturnValue(
                    SturdyGirderPavement.paveStraight(level, startPos, direction, extent, block, simulate, visited));
    }

    @Inject(method = "paveCurve", at = @At("HEAD"), cancellable = true)
    private static void cfa$paveSturdyGirderCurve(Level level, BezierConnection bc, Block block, boolean simulate,
                                                  Set<BlockPos> visited, CallbackInfoReturnable<Integer> cir) {
        if (block instanceof SturdyGirderBlock)
            cir.setReturnValue(SturdyGirderPavement.curveCost(level, bc));
    }
}
