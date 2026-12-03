package dev.yevqo.trapkit.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Local-first persistence for notes, reminders, routes, exploration and equipment snapshots. */
public final class PersonalToolsStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path ROOT = FabricLoader.getInstance().getConfigDir().resolve("trapkit/tools");

    public record Note(String id, String title, String body, String createdAt, long remindAt) {}
    public record RoutePoint(String dimension, int x, int y, int z, String label) {}
    public record Route(String id, String name, List<RoutePoint> points, String updatedAt) {
        public Route { points = points == null ? List.of() : List.copyOf(points); }
    }
    public record Visit(String dimension, int x, int y, int z, String label, String visitedAt) {}
    public record ItemEntry(String slot, String item, int count, int damage, int maxDamage) {}
    public record EquipmentSet(String id, String name, List<ItemEntry> items, String capturedAt) {
        public EquipmentSet { items = items == null ? List.of() : List.copyOf(items); }
    }

    private PersonalToolsStore() {}

    private static <T> List<T> read(String file, Class<T[]> type) throws IOException {
        Path path = ROOT.resolve(file);
        if (!Files.isRegularFile(path)) return new ArrayList<>();
        try {
            T[] values = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), type);
            return values == null ? new ArrayList<>() : new ArrayList<>(List.of(values));
        } catch (RuntimeException exception) {
            throw new IOException("Cannot read " + file + ": " + exception.getMessage(), exception);
        }
    }

    private static void write(String file, Object value) throws IOException {
        Files.createDirectories(ROOT);
        Path target = ROOT.resolve(file);
        Path temp = ROOT.resolve(file + ".tmp");
        Files.writeString(temp, GSON.toJson(value), StandardCharsets.UTF_8);
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ignored) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static synchronized List<Note> notes() throws IOException { return List.copyOf(read("notes.json", Note[].class)); }
    public static synchronized void addNote(String title, String body, long remindAt) throws IOException {
        List<Note> values = read("notes.json", Note[].class);
        values.add(new Note(UUID.randomUUID().toString(), title, body, Instant.now().toString(), remindAt));
        write("notes.json", values);
    }
    public static synchronized void deleteNote(String id) throws IOException {
        List<Note> values = read("notes.json", Note[].class);
        values.removeIf(note -> note.id().equals(id));
        write("notes.json", values);
    }

    public static synchronized List<Route> routes() throws IOException { return List.copyOf(read("routes.json", Route[].class)); }
    public static synchronized Route createRoute(String name) throws IOException {
        List<Route> values = read("routes.json", Route[].class);
        Route route = new Route(UUID.randomUUID().toString(), name, List.of(), Instant.now().toString());
        values.add(route);
        write("routes.json", values);
        return route;
    }
    public static synchronized void deleteRoute(String routeId) throws IOException {
        List<Route> values = read("routes.json", Route[].class);
        values.removeIf(route -> route.id().equals(routeId));
        write("routes.json", values);
    }
    public static synchronized Route addRoutePoint(String routeId, RoutePoint point) throws IOException {
        List<Route> values = read("routes.json", Route[].class);
        for (int i = 0; i < values.size(); i++) {
            Route route = values.get(i);
            if (!route.id().equals(routeId)) continue;
            List<RoutePoint> points = new ArrayList<>(route.points());
            points.add(point);
            Route updated = new Route(route.id(), route.name(), points, Instant.now().toString());
            values.set(i, updated);
            write("routes.json", values);
            return updated;
        }
        throw new IOException("Route not found");
    }

    public static synchronized List<Visit> visits() throws IOException { return List.copyOf(read("visits.json", Visit[].class)); }
    public static synchronized void addVisit(Visit visit) throws IOException {
        List<Visit> values = read("visits.json", Visit[].class);
        values.add(0, visit);
        if (values.size() > 1000) values = new ArrayList<>(values.subList(0, 1000));
        write("visits.json", values);
    }

    public static synchronized List<EquipmentSet> equipmentSets() throws IOException {
        return List.copyOf(read("equipment.json", EquipmentSet[].class));
    }
    public static synchronized void addEquipmentSet(EquipmentSet set) throws IOException {
        List<EquipmentSet> values = read("equipment.json", EquipmentSet[].class);
        values.add(0, set);
        write("equipment.json", values);
    }
}
