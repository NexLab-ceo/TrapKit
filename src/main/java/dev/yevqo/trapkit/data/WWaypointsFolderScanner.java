package dev.yevqo.trapkit.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Discovers valid wWaypoints JSON files.
 *
 * Every relative parent directory becomes its own TrapKit profile. Thus
 * Worlds/server-a/world.json and Worlds/server-b/world.json can never be
 * merged into the same profile.
 */
public final class WWaypointsFolderScanner {
    private static final String SCHEMA = "wwaypoints.dimension";
    private static final int SUPPORTED_FORMAT = 10;

    private WWaypointsFolderScanner() {}

    public record SourceFile(Path file, String scope, String profileKey, String extension) {}
    public record ScanResult(List<SourceFile> discovered, List<String> warnings) {
        public ScanResult {
            discovered = List.copyOf(discovered);
            warnings = List.copyOf(warnings);
        }
    }

    public static ScanResult scan(Path selectedFolder) throws IOException {
        if (selectedFolder == null || !Files.isDirectory(selectedFolder)) {
            throw new IOException("Selected wWaypoints path is not a directory");
        }

        Path root = selectedFolder.toAbsolutePath().normalize();
        List<SourceFile> found = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        try (var paths = Files.walk(root)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                    .sorted(Comparator.comparing(Path::toString))
                    .forEach(path -> inspect(root, path, found, warnings));
        }
        return new ScanResult(found, warnings);
    }

    private static void inspect(Path root, Path file, List<SourceFile> found, List<String> warnings) {
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) return;

            JsonObject json = parsed.getAsJsonObject();
            JsonElement schema = json.get("schema");
            JsonElement format = json.get("format");
            if (schema == null || !schema.isJsonPrimitive()
                    || !SCHEMA.equals(schema.getAsString())) {
                return;
            }
            if (format == null || !format.isJsonPrimitive() || !format.getAsJsonPrimitive().isNumber()) {
                warnings.add("Skipped " + root.relativize(file) + ": missing numeric format");
                return;
            }
            int version = format.getAsInt();
            if (version != SUPPORTED_FORMAT) {
                warnings.add("Skipped " + root.relativize(file) + ": unsupported wWaypoints format " + version);
                return;
            }

            JsonElement items = json.get("items");
            if (items == null || !items.isJsonArray()) {
                warnings.add("Skipped " + root.relativize(file) + ": missing items array");
                return;
            }

            String scope = scopeOf(root, file);
            found.add(new SourceFile(file, scope, profileKey(scope), "json"));
        } catch (IOException | RuntimeException exception) {
            warnings.add("Could not inspect " + root.relativize(file) + ": " + exception.getMessage());
        }
    }

    private static String scopeOf(Path root, Path file) {
        Path relativeParent = root.relativize(file).getParent();
        return relativeParent == null ? "Default" : relativeParent.toString().replace('\\\\', '/').replace('\\', '/');
    }

    private static String profileKey(String scope) {
        String normalized = scope.replace('\\\\', '/').replace('\\', '/').toLowerCase(Locale.ROOT).trim();
        return normalized.isEmpty() || normalized.equals(".") ? "default" : normalized;
    }
}
