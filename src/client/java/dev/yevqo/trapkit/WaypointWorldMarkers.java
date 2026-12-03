package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.BlockMarker;
import dev.yevqo.trapkit.data.BlueprintRuntime;
import dev.yevqo.trapkit.data.RouteRuntime;
import dev.yevqo.trapkit.data.TrapKitConfig;
import dev.yevqo.trapkit.data.BlockMarkerStore;
import dev.yevqo.trapkit.data.ExplorerRuntime;
import dev.yevqo.trapkit.data.WaypointRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gizmos.TextGizmo;

import java.io.IOException;
import java.util.List;

/** Camera-depth-tested 3D waypoint and manual block markers. */
public final class WaypointWorldMarkers {
    private static final double MAX_DISTANCE_SQUARED = 256.0 * 256.0;
    private static List<BlockMarker> manualMarkers = List.of();

    private WaypointWorldMarkers() {}

    public static List<BlockMarker> manualMarkers() { return manualMarkers; }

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
        for (var point : WaypointRuntime.worldWaypoints(dimension)) {
            double distanceSquared = client.player.distanceToSqr(point.x(), point.y(), point.z());
            if (distanceSquared > MAX_DISTANCE_SQUARED) continue;

            BlockPos pos = BlockPos.containing(point.x(), point.y(), point.z());
            int stroke = point.argb();
            int fill = (stroke & 0x00FFFFFF) | 0x38000000;
            var boxes = point.blockModelBoxes().isEmpty()
                    ? java.util.List.of(new dev.yevqo.trapkit.data.WWaypointsImporter.Box(0, 0, 0, 1, 1, 1))
                    : point.blockModelBoxes();
            for (var box : boxes) {
                GizmoProperties properties = Gizmos.cuboid(
                        new AABB(pos.getX() + box.minX(), pos.getY() + box.minY(), pos.getZ() + box.minZ(),
                                pos.getX() + box.maxX(), pos.getY() + box.maxY(), pos.getZ() + box.maxZ()),
                        GizmoStyle.strokeAndFill(stroke, 2.0f, fill));
                if (point.renderThroughWalls()) properties.setAlwaysOnTop();
            }
            if (!point.name().isBlank()) {
                GizmoProperties label = Gizmos.billboardText(point.name(),
                        new Vec3(pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5),
                        TextGizmo.Style.forColorAndCentered(stroke).withScale(0.75f));
                if (point.renderThroughWalls()) label.setAlwaysOnTop();
            }
        }

        if (TrapKitConfig.get().showRouteMarkers) RouteRuntime.active().ifPresent(route -> {
            for (int i = 0; i + 1 < route.points().size(); i++) {
                var from = route.points().get(i);
                var to = route.points().get(i + 1);
                if (!from.dimension().equals(dimension) || !to.dimension().equals(dimension)) continue;
                double fromDistance = client.player.distanceToSqr(from.x(), from.y(), from.z());
                double toDistance = client.player.distanceToSqr(to.x(), to.y(), to.z());
                if (fromDistance > MAX_DISTANCE_SQUARED && toDistance > MAX_DISTANCE_SQUARED) continue;
                Gizmos.line(new Vec3(from.x() + 0.5, from.y() + 0.5, from.z() + 0.5),
                        new Vec3(to.x() + 0.5, to.y() + 0.5, to.z() + 0.5), 0xFF63A8FF, 2.0f);
            }
            for (int index = 0; index < route.points().size(); index++) {
                var point = route.points().get(index);
                if (!point.dimension().equals(dimension)) continue;
                BlockPos routePos = new BlockPos(point.x(), point.y(), point.z());
                if (client.player.distanceToSqr(point.x(), point.y(), point.z()) > MAX_DISTANCE_SQUARED) continue;
                int color = index == RouteRuntime.nextIndex() ? 0xFFFFB347 : 0xFF63A8FF;
                Gizmos.cuboid(new AABB(routePos), GizmoStyle.strokeAndFill(color, 2.0f, 0x285A9BFF));
                if (!point.label().isBlank()) Gizmos.billboardText(point.label(),
                        new Vec3(point.x() + 0.5, point.y() + 1.3, point.z() + 0.5),
                        TextGizmo.Style.forColorAndCentered(color).withScale(0.7f));
            }
        });

        int exploredCount = 0;
        for (var visit : ExplorerRuntime.visits()) {
            if (exploredCount >= 100) break;
            if (!visit.dimension().equals(dimension)) continue;
            if (client.player.distanceToSqr(visit.x() + 0.5, visit.y() + 0.5, visit.z() + 0.5)
                    > MAX_DISTANCE_SQUARED) continue;
            BlockPos explored = new BlockPos(visit.x(), visit.y(), visit.z());
            Gizmos.cuboid(new AABB(explored), GizmoStyle.stroke(0xFFB58CFF, 1.0f));
            if (exploredCount < 10) Gizmos.billboardText("Visited",
                    new Vec3(visit.x() + 0.5, visit.y() + 1.2, visit.z() + 0.5),
                    TextGizmo.Style.forColorAndCentered(0xFFB58CFF).withScale(0.65f));
            exploredCount++;
        }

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
            BlockPos markerPos = new BlockPos(marker.x(), marker.y(), marker.z());
            long phase = System.currentTimeMillis() / 250L;
            switch (marker.style()) {
                case FILLED -> Gizmos.cuboid(new AABB(markerPos),
                        GizmoStyle.strokeAndFill(marker.argb(), 1.0f, (marker.argb() & 0x00FFFFFF) | 0x66000000));
                case PULSE -> {
                    int alpha = (int) (48 + (phase % 4) * 28);
                    int fill = (marker.argb() & 0x00FFFFFF) | (alpha << 24);
                    Gizmos.cuboid(new AABB(markerPos), GizmoStyle.strokeAndFill(marker.argb(), 2.0f, fill));
                }
                case BEAM -> Gizmos.cuboid(new AABB(marker.x(), marker.y(), marker.z(),
                                marker.x() + 1.0, marker.y() + 6.0, marker.z() + 1.0),
                        GizmoStyle.strokeAndFill(marker.argb(), 2.0f, 0x1833AAFF));
                case LABEL -> {
                    Gizmos.cuboid(new AABB(markerPos), GizmoStyle.stroke(marker.argb(), 2.0f));
                    Gizmos.billboardText(marker.name(), new Vec3(marker.x() + 0.5, marker.y() + 1.3, marker.z() + 0.5),
                            TextGizmo.Style.forColorAndCentered(marker.argb()).withScale(0.7f));
                }
                case OUTLINE -> Gizmos.cuboid(new AABB(markerPos), GizmoStyle.stroke(marker.argb(), 2.0f));
            }
        }
    }
}
