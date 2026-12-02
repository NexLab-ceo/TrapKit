package dev.yevqo.trapkit.data;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/** Client runtime cache for isolated imported waypoint profiles. */
public final class WaypointRuntime {
    private static List<WaypointProfileStore.Profile> profiles = List.of();
    private static String activeProfileKey = "";
    private static String lastError = "";

    private WaypointRuntime() {}

    public static void reload() {
        try {
            profiles = WaypointProfileStore.loadAll();
            lastError = "";
            if (profiles.stream().noneMatch(p -> p.key().equals(activeProfileKey))) {
                activeProfileKey = profiles.isEmpty() ? "" : profiles.get(0).key();
            }
        } catch (IOException | RuntimeException exception) {
            lastError = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
            profiles = List.of();
            activeProfileKey = "";
        }
    }

    public static List<WaypointProfileStore.Profile> profiles() {
        return profiles;
    }

    public static Optional<WaypointProfileStore.Profile> activeProfile() {
        return profiles.stream().filter(p -> p.key().equals(activeProfileKey)).findFirst();
    }

    public static void select(String key) {
        if (profiles.stream().anyMatch(p -> p.key().equals(key))) activeProfileKey = key;
    }

    /** Select a profile when its folder/name matches the connected server or local world. */
    public static boolean selectForIdentity(String identity) {
        if (identity == null || identity.isBlank()) return false;
        String normalized = identity.trim().replace('\\\\', '/').toLowerCase(java.util.Locale.ROOT);
        return profiles.stream()
                .filter(profile -> {
                    String key = profile.key().replace('\\\\', '/').toLowerCase(java.util.Locale.ROOT);
                    String name = profile.name().replace('\\\\', '/').toLowerCase(java.util.Locale.ROOT);
                    return key.equals(normalized) || name.equals(normalized)
                            || key.endsWith("/" + normalized) || name.endsWith("/" + normalized)
                            || key.contains("/" + normalized + "/");
                })
                .findFirst()
                .map(profile -> {
                    activeProfileKey = profile.key();
                    return true;
                }).orElse(false);
    }

    public static List<WWaypointsImporter.ImportedWaypoint> visibleWaypoints(String dimension) {
        return activeProfile().map(p -> p.waypoints().stream()
                .filter(w -> !w.hidden())
                .filter(w -> w.dimension().equals(dimension))
                .toList()).orElseGet(List::of);
    }

    public static String lastError() {
        return lastError;
    }
}
