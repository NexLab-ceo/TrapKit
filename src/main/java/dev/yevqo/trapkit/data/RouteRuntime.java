package dev.yevqo.trapkit.data;

import java.util.Optional;

public final class RouteRuntime {
    private static String activeRouteId = "";
    private RouteRuntime() {}
    public static void select(String id) { activeRouteId = id == null ? "" : id; }
    public static Optional<PersonalToolsStore.Route> active() {
        try {
            return PersonalToolsStore.routes().stream().filter(r -> r.id().equals(activeRouteId)).findFirst();
        } catch (java.io.IOException exception) {
            return Optional.empty();
        }
    }
}
