package dev.hail.create_fantasizing.mixin;

import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackPlacement;
import com.simibubi.create.content.trains.track.TrackPlacement.PlacementInfo;
import dev.hail.create_fantasizing.block.CFABlocks;
import dev.hail.create_fantasizing.block.sturdy_girder.SturdyGirderBlock;
import dev.hail.create_fantasizing.block.sturdy_girder.SturdyGirderPavement;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Set;

/**
 * By Deepseek V4.1 Flash 1017:
 * <p>
 * Sturdy Girders are wall-like pavement, just like Create's Metal Girder: the
 * curved support is part of the track connection itself and therefore only
 * has to be paid for, never placed as individual blocks along the curve.
 * Create takes that decision inside {@code TrackPaver#paveCurve} through a
 * call to {@code isWallLike}, which another girder mod is free to redirect.
 * When that happens our girder silently falls back to being paved like a
 * normal block: its curved support is not paid for while a curve full of
 * girder blocks is placed and dropped again later.
 * <p>
 * Handling the complete pavement of our girder at the entry point, without
 * going through any of Create's internal per-block branches, keeps the cost
 * and the placed blocks correct no matter which internal call another mod
 * patches.
 */
@Mixin(TrackPlacement.class)
public abstract class TrackPlacementMixin {

    /**
     * The off hand item is the authority on whether the curve carries a
     * girder. Deriving it here as well keeps the curved support working even
     * when another mod replaces the item check in {@code TrackBlockItem}.
     */
    @ModifyVariable(method = "tryConnect", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static boolean cfa$sturdyGirderCountsAsGirder(boolean girder, Level level, Player player) {
        return girder || player != null && CFABlocks.STURDY_GIRDER.isIn(player.getOffhandItem());
    }

    @Inject(method = "paveTracks", at = @At("HEAD"), cancellable = true)
    private static void cfa$paveSturdyGirders(Level level, PlacementInfo info, BlockItem blockItem, boolean simulate,
                                              CallbackInfo ci) {
        Block block = blockItem.getBlock();
        if (!(block instanceof SturdyGirderBlock))
            return;

        info.requiredPavement = 0;
        PlacementInfoAccessor accessor = (PlacementInfoAccessor) info;
        if (block instanceof EntityBlock
                || block.defaultBlockState().getCollisionShape(level, accessor.cfa$getPos1()).isEmpty()) {
            ci.cancel();
            return;
        }

        Set<BlockPos> visited = new HashSet<>();

        for (boolean first : Iterate.trueAndFalse) {
            int extent = (first ? accessor.cfa$getEnd1Extent() : accessor.cfa$getEnd2Extent())
                    + (accessor.cfa$getCurve() != null ? 1 : 0);
            Vec3 axis = first ? accessor.cfa$getAxis1() : accessor.cfa$getAxis2();
            BlockPos pavePos = first ? accessor.cfa$getPos1() : accessor.cfa$getPos2();
            info.requiredPavement +=
                    SturdyGirderPavement.paveStraight(level, pavePos.below(), axis, extent, block, simulate, visited);
        }

        BezierConnection curve = accessor.cfa$getCurve();
        info.requiredPavement += SturdyGirderPavement.curveCost(level, curve);

        ci.cancel();
    }
}
