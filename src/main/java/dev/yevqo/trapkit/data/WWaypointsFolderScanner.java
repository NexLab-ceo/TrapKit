package dev.yevqo.trapkit.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Discovers JSON waypoint files in a wWaypoints directory.
 * The relative parent directory is retained as the world/server profile scope.
 */
public final class WWaypointsFolderScanner {
    private WWaypointsFolderScanner() {}

    public record SourceFile(Path file, String scope, String profileKey, String extension) {}
    public record ScanResult(List<SourceFile> discovered, List<String> warnings) {
        public ScanResult {
            discovered = List.copyOf(discovered);
            warnings = List.copyOf(warnings);
        }
    }

    public static ScanResult scan(Path selectedFolder) throws IOException {
        if (!Files.isDirectory(selectedFolder)) {
            throw new IOException("Selected wWaypoints path is not a directory");
        }
        Path root = selectedFolder.toAbsolutePath().normalize();
        List<SourceFile> found = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        try (var paths = Files.walk(root)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                    .sorted(Comparator.comparing(Path::toString))
                    .forEach(path -> {
                        try {
                            String prefix = Files.readString(path).stripLeading();
                            if (!prefix.startsWith("{") || !prefix.contains("schema")) {
                                return;
                            }
                            String scope = scopeOf(root, path);
                            found.add(new SourceFile(path, scope, profileKey(scope), "json"));
                        } catch (IOException exception) {
                            warnings.add("Could not read " + root.relativize(path) + ": " + exception.getMessage());
                        }
                    });
        }
        return new ScanResult(found, warnings);
    }

    private static String scopeOf(Path root, Path file) {
        Path relativeParent = root.relativize(file).getParent();
        return relativeParent == null ? "Default" : relativeParent.toString().replace(java.io.File.separatorChar, '/');
    }

    private static String profileKey(String scope) {
        String normalized = scope.toLowerCase(Locale.ROOT).replace(java.io.File.separatorChar, '/').trim();
        return normalized.isEmpty() || normalized.equals(".") ? "default" : normalized;
    }
}
