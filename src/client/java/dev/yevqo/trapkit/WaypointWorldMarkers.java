package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.WaypointRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;

/** Camera-depth-tested 3D waypoint boxes, submitted once per client tick. */
public final class WaypointWorldMarkers {
    private static final double MAX_DISTANCE_SQUARED = 256.0 * 256.0;

    private WaypointWorldMarkers() {}

    public static void submit() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.options.hideGui) return;

        String dimension = client.level.dimension().identifier().toString();
        for (var point : WaypointRuntime.visibleWaypoints(dimension)) {
            double distanceSquared = client.player.distanceToSqr(point.x(), point.y(), point.z());
            if (distanceSquared > MAX_DISTANCE_SQUARED) continue;

            BlockPos pos = BlockPos.containing(point.x(), point.y(), point.z());
            int stroke = point.argb();
            int fill = (stroke & 0x00FFFFFF) | 0x38000000;
            GizmoProperties properties = Gizmos.cuboid(
                    new AABB(pos),
                    GizmoStyle.strokeAndFill(stroke, 2.0f, fill)
            );
            if (point.renderThroughWalls()) properties.setAlwaysOnTop();
        }
    }
}
