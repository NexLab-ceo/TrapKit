package dev.yevqo.trapkit.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Persistent, isolated storage for imported world/server waypoint profiles. */
public final class WaypointProfileStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path ROOT = FabricLoader.getInstance().getConfigDir().resolve("trapkit/profiles");

    private WaypointProfileStore() {}

    public record Profile(String key, String name, String source, String dimension,
                          String importedAt, List<WWaypointsImporter.ImportedWaypoint> waypoints) {
        public Profile {
            waypoints = List.copyOf(waypoints);
        }
    }

    public static Profile importFile(WWaypointsFolderScanner.SourceFile source, String dimension)
            throws IOException {
        WWaypointsImporter.ImportResult result = WWaypointsImporter.read(source.file(), dimension);
        String key = safeKey(source.profileKey());
        String displayName = source.scope().equals("Default")
                ? source.file().getFileName().toString()
                : source.scope().replace('\\', '/');
        List<WWaypointsImporter.ImportedWaypoint> merged = new ArrayList<>();
        for (Profile existing : loadAll()) {
            if (existing.key().equals(key)) {
                merged.addAll(existing.waypoints());
                break;
            }
        }
        java.util.Set<java.util.UUID> knownIds = new java.util.HashSet<>();
        for (WWaypointsImporter.ImportedWaypoint waypoint : merged) knownIds.add(waypoint.id());
        for (WWaypointsImporter.ImportedWaypoint waypoint : result.waypoints()) {
            if (knownIds.add(waypoint.id())) merged.add(waypoint);
        }
        Profile profile = new Profile(key, displayName, source.file().toAbsolutePath().toString(),
                dimension, Instant.now().toString(), merged);
        save(profile);
        return profile;
    }

    public static void save(Profile profile) throws IOException {
        Path root = ROOT.toAbsolutePath().normalize();
        Path target = root.resolve(safeKey(profile.key())).resolve("profile.json").normalize();
        if (!target.startsWith(root)) throw new IOException("Invalid profile path");
        Files.createDirectories(target.getParent());
        Files.writeString(target, GSON.toJson(profile), StandardCharsets.UTF_8);
    }

    public static List<Profile> loadAll() throws IOException {
        List<Profile> profiles = new ArrayList<>();
        if (!Files.isDirectory(ROOT)) return profiles;
        try (var files = Files.walk(ROOT)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equals("profile.json"))
                    .sorted()
                    .forEach(path -> {
                        try {
                            Profile profile = GSON.fromJson(
                                    Files.readString(path, StandardCharsets.UTF_8), Profile.class);
                            if (profile != null) profiles.add(profile);
                        } catch (RuntimeException | IOException ignored) {
                            // A damaged profile is isolated; other profiles remain usable.
                        }
                    });
        }
        return List.copyOf(profiles);
    }


    public static Profile createEmptyProfile(String key, String name, String dimension) throws IOException {
        String safe = safeKey(key);
        for (Profile existing : loadAll()) {
            if (existing.key().equals(safe)) return existing;
        }
        Profile profile = new Profile(safe, name, "manual", dimension,
                Instant.now().toString(), List.of());
        save(profile);
        return profile;
    }

    public static void addWaypoint(String profileKey, WWaypointsImporter.ImportedWaypoint waypoint)
            throws IOException {
        for (Profile profile : loadAll()) {
            if (!profile.key().equals(profileKey)) continue;
            List<WWaypointsImporter.ImportedWaypoint> values = new ArrayList<>(profile.waypoints());
            values.removeIf(existing -> existing.id().equals(waypoint.id()));
            values.add(waypoint);
            save(new Profile(profile.key(), profile.name(), profile.source(), profile.dimension(),
                    Instant.now().toString(), values));
            return;
        }
        throw new IOException("Waypoint profile not found");
    }

    public static void deleteWaypoint(String profileKey, java.util.UUID waypointId) throws IOException {
        for (Profile profile : loadAll()) {
            if (!profile.key().equals(profileKey)) continue;
            List<WWaypointsImporter.ImportedWaypoint> values = new ArrayList<>(profile.waypoints());
            values.removeIf(existing -> existing.id().equals(waypointId));
            save(new Profile(profile.key(), profile.name(), profile.source(), profile.dimension(),
                    Instant.now().toString(), values));
            return;
        }
        throw new IOException("Waypoint profile not found");
    }

    private static String safeKey(String key) {
        String normalized = key == null ? "default" : key.replace('\\', '/').trim();
        if (normalized.isEmpty() || normalized.equals(".")) return "default";
        for (String part : normalized.split("/")) {
            if (part.equals("..") || part.isBlank()) throw new IllegalArgumentException("Invalid profile key");
        }
        return normalized;
    }
}
