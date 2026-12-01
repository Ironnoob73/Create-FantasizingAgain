package dev.hail.create_fantasizing.mixin;

import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackPlacement.PlacementInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * By Deepseek V4.1 Flash 1017:
 * Exposes the fields of Create's placement info that are otherwise private to
 * its package, so the Sturdy Girder pavement can be handled in one place.
 */
@Mixin(PlacementInfo.class)
public interface PlacementInfoAccessor {

    @Accessor("curve")
    BezierConnection cfa$getCurve();

    @Accessor("end1Extent")
    int cfa$getEnd1Extent();

    @Accessor("end2Extent")
    int cfa$getEnd2Extent();

    @Accessor("axis1")
    Vec3 cfa$getAxis1();

    @Accessor("axis2")
    Vec3 cfa$getAxis2();

    @Accessor("pos1")
    BlockPos cfa$getPos1();

    @Accessor("pos2")
    BlockPos cfa$getPos2();
}
