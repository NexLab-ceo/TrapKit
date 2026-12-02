package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.WWaypointsImporter;
import dev.yevqo.trapkit.data.WaypointRuntime;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.Comparator;

/** Compact nearest-waypoint HUD for the currently selected profile. */
public final class WaypointHud {
    private WaypointHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(TrapKitClient.MOD_ID, "waypoint_hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null || client.level == null || client.options.hideGui) return;

                    String dimension = client.level.dimension().location().toString();
                    var nearest = WaypointRuntime.visibleWaypoints(dimension).stream()
                            .sorted(Comparator.comparingDouble(point ->
                                    client.player.distanceToSqr(point.x(), point.y(), point.z())))
                            .limit(5)
                            .toList();
                    if (nearest.isEmpty()) return;

                    int x = 8;
                    int y = 8;
                    graphics.drawString(client.font, "TrapKit • Waypoints", x, y, 0xFFE7ECF3, true);
                    y += 13;
                    for (var point : nearest) {
                        double distance = Math.sqrt(client.player.distanceToSqr(
                                point.x(), point.y(), point.z()));
                        String name = point.name().isBlank() ? "Waypoint" : point.name();
                        String line = name + "  " + Math.round(distance) + "m";
                        graphics.drawString(client.font, line, x, y, point.argb(), true);
                        y += 11;
                    }
                }
        );
    }
}
