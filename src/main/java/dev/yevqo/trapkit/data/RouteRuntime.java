package dev.yevqo.trapkit.data;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/** Cached active route; rendering code never performs disk IO per frame. */
public final class RouteRuntime {
    private static String activeRouteId = "";
    private static int nextIndex;
    private static List<PersonalToolsStore.Route> routes = List.of();
    private RouteRuntime() {}

    public static synchronized void reload() {
        try {
            routes = PersonalToolsStore.routes();
            if (routes.stream().noneMatch(route -> route.id().equals(activeRouteId))) {
                activeRouteId = routes.isEmpty() ? "" : routes.get(routes.size() - 1).id();
                nextIndex = 0;
            }
        } catch (IOException ignored) {
            routes = List.of();
        }
    }

    public static synchronized void select(String id) {
        reload();
        if (id == null) id = "";
        if (!id.equals(activeRouteId)) nextIndex = 0;
        activeRouteId = id;
    }

    public static synchronized Optional<PersonalToolsStore.Route> active() {
        return routes.stream().filter(r -> r.id().equals(activeRouteId)).findFirst();
    }

    public static synchronized Optional<PersonalToolsStore.RoutePoint> nextPoint() {
        return active().filter(route -> nextIndex < route.points().size())
                .map(route -> route.points().get(nextIndex));
    }

    public static synchronized void advance() {
        active().ifPresent(route -> nextIndex = Math.min(nextIndex + 1, route.points().size()));
    }

    public static synchronized int nextIndex() { return nextIndex; }
}
