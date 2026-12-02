package dev.yevqo.trapkit.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Persistent client-only store for manually marked blocks. */
public final class BlockMarkerStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("trapkit/block-markers.json");

    private BlockMarkerStore() {}

    public static synchronized List<BlockMarker> load() throws IOException {
        if (!Files.isRegularFile(FILE)) return List.of();
        try {
            BlockMarker[] markers = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8),
                    BlockMarker[].class);
            return markers == null ? List.of() : List.of(markers);
        } catch (RuntimeException exception) {
            throw new IOException("Cannot read block markers: " + exception.getMessage(), exception);
        }
    }

    public static synchronized void add(BlockMarker marker) throws IOException {
        List<BlockMarker> markers = new ArrayList<>(load());
        markers.removeIf(existing -> existing.x() == marker.x() && existing.y() == marker.y()
                && existing.z() == marker.z() && existing.dimension().equals(marker.dimension()));
        markers.add(marker);
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE, GSON.toJson(markers), StandardCharsets.UTF_8);
    }

    public static synchronized void delete(UUID id) throws IOException {
        List<BlockMarker> markers = new ArrayList<>(load());
        markers.removeIf(marker -> marker.id().equals(id));
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE, GSON.toJson(markers), StandardCharsets.UTF_8);
    }
}
