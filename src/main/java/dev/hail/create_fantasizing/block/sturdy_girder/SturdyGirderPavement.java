package dev.hail.create_fantasizing.block.sturdy_girder;

import com.simibubi.create.content.decoration.girder.GirderBlock;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * By Deepseek V4.1 Flash 1017:
 * Pavement logic for Sturdy Girders used as curved-track supports.
 * <p>
 * Sturdy Girders are wall-like, just like Create's Metal Girder: along the
 * straight approaches they are placed on both sides of the track, and the
 * curved part is a part of the track connection itself which only needs to be
 * paid for, never placed as blocks. Keeping this in one place lets both the
 * regular pavement entry point and Create's lower-level paver use the exact
 * same rules.
 */
public final class SturdyGirderPavement {

    private SturdyGirderPavement() {
    }

    /**
     * Wall-like counterpart of {@code TrackPaver#paveStraight}.
     */
    public static int paveStraight(Level level, BlockPos startPos, Vec3 direction, int extent, Block block,
                                   boolean simulate, Set<BlockPos> visited) {
        BlockState state = block.defaultBlockState();
        if (state.getBlock() instanceof GirderBlock) {
            for (Direction d : Iterate.horizontalDirections) {
                if (!Vec3.atLowerCornerOf(d.getNormal()).equals(direction))
                    continue;
                state = state.setValue(GirderBlock.TOP, false)
                        .setValue(GirderBlock.BOTTOM, false)
                        .setValue(GirderBlock.AXIS, d.getAxis())
                        .setValue(d.getAxis() == Axis.X ? GirderBlock.X : GirderBlock.Z, true);
            }
        }

        Vec3 start = VecHelper.getCenterOf(startPos);
        Vec3 mainNormal = direction.cross(new Vec3(0, 1, 0));

        Set<BlockPos> toPlaceOn = new HashSet<>();
        for (int i = 0; i < extent; i++) {
            Vec3 offset = direction.scale(i);
            Vec3 mainPos = start.add(offset.x, offset.y, offset.z);
            toPlaceOn.add(BlockPos.containing(mainPos.add(mainNormal)));
            toPlaceOn.add(BlockPos.containing(mainPos.subtract(mainNormal)));
        }

        int itemsNeeded = 0;
        for (BlockPos pos : toPlaceOn) {
            if (!visited.add(pos))
                continue;
            if (placeBlockIfFree(level, pos, state, simulate))
                itemsNeeded++;
        }

        return itemsNeeded;
    }

    /**
     * Cost of the curved support. On the server the connection itself records
     * whether it carries a girder, so a missing support must not be charged
     * for. The client preview builds its temporary connection without that
     * flag, so it still has to show the cost of the support it is previewing.
     */
    public static int curveCost(Level level, BezierConnection curve) {
        if (curve == null || !level.isClientSide && !curve.hasGirder)
            return 0;
        return ((curve.getSegmentCount() + 1) / 2) * 2;
    }

    private static boolean placeBlockIfFree(Level level, BlockPos pos, BlockState state, boolean simulate) {
        BlockState stateAtPos = level.getBlockState(pos);
        if (stateAtPos.getBlock() == state.getBlock() || !stateAtPos.canBeReplaced())
            return false;
        if (!simulate)
            level.setBlock(pos, ProperWaterloggedBlock.withWater(level, state, pos), Block.UPDATE_ALL);
        return true;
    }
}
