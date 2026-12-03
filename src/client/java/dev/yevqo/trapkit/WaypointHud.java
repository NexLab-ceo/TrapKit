package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.RouteRuntime;
import dev.yevqo.trapkit.data.TrapKitConfig;
import dev.yevqo.trapkit.data.WaypointRuntime;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.Comparator;

/** Nearest waypoint list and active route navigation HUD. */
public final class WaypointHud {
    private WaypointHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(TrapKitClient.MOD_ID, "waypoint_hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null || client.level == null || client.options.hideGui
                            || !TrapKitConfig.get().waypointHud) return;

                    String dimension = client.level.dimension().identifier().toString();
                    var nearest = WaypointRuntime.visibleWaypoints(dimension).stream()
                            .sorted(Comparator.comparingDouble(point ->
                                    client.player.distanceToSqr(point.x(), point.y(), point.z())))
                            .limit(5)
                            .toList();
                    int x = 8;
                    int y = 8;
                    if (!nearest.isEmpty()) {
                        graphics.drawString(client.font, "TrapKit • Waypoints", x, y, 0xFFE7ECF3, true);
                        y += 13;
                        for (var point : nearest) {
                            double distance = Math.sqrt(client.player.distanceToSqr(
                                    point.x(), point.y(), point.z()));
                            String name = point.name().isBlank() ? "Waypoint" : point.name();
                            graphics.drawString(client.font, name + "  " + Math.round(distance) + "m",
                                    x, y, point.argb(), true);
                            y += 11;
                        }
                    }
                    var next = RouteRuntime.nextPoint();
                    if (next.isPresent() && next.get().dimension().equals(dimension)) {
                        var point = next.get();
                        double distance = Math.sqrt(client.player.distanceToSqr(point.x(), point.y(), point.z()));
                        y += 5;
                        graphics.drawString(client.font, "Route → " + point.label() + "  "
                                + Math.round(distance) + "m", x, y, 0xFFFFB347, true);
                    }
                }
        );
    }
}
