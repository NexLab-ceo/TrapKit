package dev.yevqo.trapkit.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Recursively discovers wWaypoints exports belonging to separate worlds/servers.
 * JSON payloads are parsed by WWaypointsImporter even when stored with a .txt suffix.
 * Unknown plain-text formats are reported, never guessed or silently discarded.
 */
public final class WWaypointsFolderScanner {
    private WWaypointsFolderScanner() {}

    public record SourceFile(Path file, String scope, String extension) {}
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
                    .filter(path -> {
                        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
                        return name.endsWith(".json") || name.endsWith(".txt");
                    })
                    .sorted(Comparator.comparing(Path::toString))
                    .forEach(path -> {
                        try {
                            String text = Files.readString(path, StandardCharsets.UTF_8).stripLeading();
                            String extension = extension(path);
                            if (text.startsWith("{") && text.contains("\"wwaypoints.dimension\"")) {
                                found.add(new SourceFile(path, scopeOf(root, path), extension));
                            } else if (extension.equals("txt")) {
                                warnings.add("Unrecognized TXT format (kept for review): " + root.relativize(path));
                            }
                        } catch (IOException exception) {
                            warnings.add("Could not read " + root.relativize(path) + ": " + exception.getMessage());
                        }
                    });
        }
        return new ScanResult(found, warnings);
    }

    private static String scopeOf(Path root, Path file) {
        Path relativeParent = root.relativize(file).getParent();
        return relativeParent == null ? "Default" : relativeParent.toString().replace('\\', '/');
    }

    private static String extension(Path path) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
