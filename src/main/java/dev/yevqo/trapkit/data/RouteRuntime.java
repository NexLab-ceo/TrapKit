package dev.yevqo.trapkit.data;

import java.util.Optional;

public final class RouteRuntime {
    private static String activeRouteId = "";
    private static int nextIndex;
    private RouteRuntime() {}
    public static void select(String id) {
        if (id == null || !id.equals(activeRouteId)) nextIndex = 0;
        activeRouteId = id == null ? "" : id;
    }
    public static Optional<PersonalToolsStore.Route> active() {
        try {
            return PersonalToolsStore.routes().stream().filter(r -> r.id().equals(activeRouteId)).findFirst();
        } catch (java.io.IOException exception) {
            return Optional.empty();
        }
    }
    public static Optional<PersonalToolsStore.RoutePoint> nextPoint() {
        return active().filter(route -> nextIndex < route.points().size())
                .map(route -> route.points().get(nextIndex));
    }
    public static void advance() {
        active().ifPresent(route -> nextIndex = Math.min(nextIndex + 1, route.points().size()));
    }
    public static int nextIndex() { return nextIndex; }
}
