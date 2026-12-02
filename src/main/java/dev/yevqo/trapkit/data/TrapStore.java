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

/** Local JSON persistence for trap records. No server-side data is required. */
public final class TrapStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("trapkit/traps.json");

    private TrapStore() {}

    public static synchronized List<TrapRecord> load() throws IOException {
        if (!Files.isRegularFile(FILE)) return List.of();
        try {
            TrapRecord[] records = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8),
                    TrapRecord[].class);
            return records == null ? List.of() : List.of(records);
        } catch (RuntimeException exception) {
            throw new IOException("Cannot read TrapKit traps: " + exception.getMessage(), exception);
        }
    }

    public static synchronized void save(List<TrapRecord> records) throws IOException {
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE, GSON.toJson(records), StandardCharsets.UTF_8);
    }

    public static synchronized TrapRecord create(String name, TrapType type) throws IOException {
        List<TrapRecord> records = new ArrayList<>(load());
        TrapRecord record = new TrapRecord(name, type);
        records.add(record);
        save(records);
        return record;
    }

    public static synchronized void update(TrapRecord updated) throws IOException {
        List<TrapRecord> records = new ArrayList<>(load());
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).id().equals(updated.id())) {
                records.set(i, updated);
                save(records);
                return;
            }
        }
        records.add(updated);
        save(records);
    }

    public static synchronized void delete(UUID id) throws IOException {
        List<TrapRecord> records = new ArrayList<>(load());
        records.removeIf(record -> record.id().equals(id));
        save(records);
    }
}
