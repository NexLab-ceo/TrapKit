package dev.yevqo.trapkit.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** User-configurable client rendering and helper settings. */
public final class TrapKitConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("trapkit/settings.json");
    private static TrapKitConfig INSTANCE = new TrapKitConfig();

    public boolean autoBlockHighlight = true;
    public boolean waypointHud = true;
    public boolean autoHighlightThroughWalls = false;
    public int autoHighlightRange = 8;
    public boolean showRouteMarkers = true;

    private TrapKitConfig() {}
    public static synchronized TrapKitConfig get() { return INSTANCE; }
    public static synchronized void load() {
        if (!Files.isRegularFile(FILE)) return;
        try {
            TrapKitConfig loaded = GSON.fromJson(Files.readString(FILE), TrapKitConfig.class);
            if (loaded != null) INSTANCE = loaded;
        } catch (IOException | RuntimeException ignored) {
            INSTANCE = new TrapKitConfig();
        }
        INSTANCE.autoHighlightRange = Math.max(4, Math.min(16, INSTANCE.autoHighlightRange));
    }
    public static synchronized void save() throws IOException {
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE, GSON.toJson(INSTANCE));
    }
}
