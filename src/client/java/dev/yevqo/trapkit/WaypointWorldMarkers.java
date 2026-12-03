package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.BlockMarker;
import dev.yevqo.trapkit.data.BlueprintRuntime;
import dev.yevqo.trapkit.data.RouteRuntime;
import dev.yevqo.trapkit.data.TrapKitConfig;
import dev.yevqo.trapkit.data.BlockMarkerStore;
import dev.yevqo.trapkit.data.WaypointRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;

import java.io.IOException;
import java.util.List;

/** Camera-depth-tested 3D waypoint and manual block markers. */
public final class WaypointWorldMarkers {
    private static final double MAX_DISTANCE_SQUARED = 256.0 * 256.0;
    private static List<BlockMarker> manualMarkers = List.of();

    private WaypointWorldMarkers() {}

    public static void reloadManualMarkers() {
        try {
            manualMarkers = BlockMarkerStore.load();
        } catch (IOException exception) {
            TrapKitClient.LOGGER.error("Could not load manual block markers", exception);
            manualMarkers = List.of();
        }
    }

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
                    new AABB(pos), GizmoStyle.strokeAndFill(stroke, 2.0f, fill));
            if (point.renderThroughWalls()) properties.setAlwaysOnTop();
        }

        if (TrapKitConfig.get().showRouteMarkers) RouteRuntime.active().ifPresent(route -> {
            int index = 0;
            for (var point : route.points()) {
                if (!point.dimension().equals(dimension)) continue;
                BlockPos routePos = new BlockPos(point.x(), point.y(), point.z());
                int color = index == RouteRuntime.nextIndex() ? 0xFFFFB347 : 0xFF63A8FF;
                Gizmos.cuboid(new AABB(routePos), GizmoStyle.strokeAndFill(color, 2.0f, 0x285A9BFF));
                index++;
            }
        });

        if (BlueprintRuntime.ghostPreview()) {
            BlueprintRuntime.active().ifPresent(model -> {
                BlockPos anchor = client.player.blockPosition();
                int rendered = 0;
                for (var block : model.blocks()) {
                    if (BlueprintRuntime.layer() >= 0 && block.y() != BlueprintRuntime.layer()) continue;
                    if (rendered++ >= 900) break;
                    BlockPos ghost = anchor.offset(block.x(), block.y(), block.z());
                    if (ghost.distToCenterSqr(client.player.position()) > MAX_DISTANCE_SQUARED) continue;
                    int color = 0xA060B8FF;
                    Gizmos.cuboid(new AABB(ghost),
                            GizmoStyle.strokeAndFill(color, 1.0f, 0x2860B8FF));
                }
            });
        }

        for (BlockMarker marker : manualMarkers) {
            if (!marker.dimension().equals(dimension)) continue;
            double distanceSquared = client.player.distanceToSqr(
                    marker.x() + 0.5, marker.y() + 0.5, marker.z() + 0.5);
            if (distanceSquared > MAX_DISTANCE_SQUARED) continue;
            Gizmos.cuboid(new AABB(new BlockPos(marker.x(), marker.y(), marker.z())),
                    GizmoStyle.stroke(marker.argb(), 2.0f));
        }
    }
}
