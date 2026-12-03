package dev.yevqo.trapkit.data;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Locale;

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
        String normalized = normalizeIdentity(identity);
        activeProfileKey = "";
        return profiles.stream()
                .filter(profile -> {
                    String key = normalizeIdentity(profile.key());
                    String name = normalizeIdentity(profile.name());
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

    private static String normalizeIdentity(String value) {
        String normalized = value.trim().replace((char) 92, '/').toLowerCase(Locale.ROOT);
        if (normalized.indexOf(':') == normalized.lastIndexOf(':') && normalized.contains(":")) {
            int separator = normalized.lastIndexOf(':');
            if (normalized.substring(separator + 1).matches("[0-9]+")) normalized = normalized.substring(0, separator);
        }
        while (normalized.endsWith("/")) normalized = normalized.substring(0, normalized.length() - 1);
        return normalized;
    }

    public static List<WWaypointsImporter.ImportedWaypoint> visibleWaypoints(String dimension) {
        return activeProfile().map(p -> p.waypoints().stream()
                .filter(w -> !w.hidden())
                .filter(w -> w.dimension().equals(dimension))
                .toList()).orElseGet(List::of);
    }

    public static List<WWaypointsImporter.ImportedWaypoint> hudWaypoints(String dimension) {
        return visibleWaypoints(dimension).stream()
                .filter(w -> w.displayMode().equalsIgnoreCase("both")
                        || w.displayMode().equalsIgnoreCase("hud"))
                .toList();
    }

    public static List<WWaypointsImporter.ImportedWaypoint> worldWaypoints(String dimension) {
        return visibleWaypoints(dimension).stream()
                .filter(w -> w.displayMode().equalsIgnoreCase("both")
                        || w.displayMode().equalsIgnoreCase("world"))
                .toList();
    }

    public static String lastError() {
        return lastError;
    }
}
