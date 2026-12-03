package dev.yevqo.trapkit.data;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** User-managed local blueprint library. The default library is intentionally empty. */
public final class BlueprintLibraryStore {
    private static final Path ROOT = FabricLoader.getInstance().getConfigDir().resolve("trapkit/blueprints");
    public record Entry(String fileName, String name, int blockCount) {}
    private BlueprintLibraryStore() {}

    public static synchronized Entry save(BlueprintModel model) throws IOException {
        Files.createDirectories(ROOT);
        String slug = model.name().toLowerCase(java.util.Locale.ROOT)
                .replaceAll("[^a-z0-9._-]+", "-").replaceAll("^-|-$", "");
        if (slug.isBlank()) slug = "blueprint";
        Path target = ROOT.resolve(slug + ".tktrap");
        int suffix = 2;
        while (Files.exists(target)) target = ROOT.resolve(slug + "-" + suffix++ + ".tktrap");
        BlueprintStore.write(target, model);
        return new Entry(target.getFileName().toString(), model.name(), model.blocks().size());
    }

    public static synchronized List<Entry> list() throws IOException {
        if (!Files.isDirectory(ROOT)) return List.of();
        List<Entry> entries = new ArrayList<>();
        try (var files = Files.list(ROOT)) {
            for (Path path : files.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".tktrap"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString())).toList()) {
                try {
                    BlueprintModel model = BlueprintStore.read(path);
                    entries.add(new Entry(path.getFileName().toString(), model.name(), model.blocks().size()));
                } catch (IOException ignored) {
                    // Ignore a damaged library entry without hiding the rest of the library.
                }
            }
        }
        return List.copyOf(entries);
    }

    public static synchronized BlueprintModel load(String fileName) throws IOException {
        Path root = ROOT.toAbsolutePath().normalize();
        Path target = root.resolve(fileName).normalize();
        if (!target.startsWith(root) || !target.getFileName().toString().endsWith(".tktrap"))
            throw new IOException("Invalid blueprint library entry");
        return BlueprintStore.read(target);
    }

    public static synchronized void delete(String fileName) throws IOException {
        Path root = ROOT.toAbsolutePath().normalize();
        Path target = root.resolve(fileName).normalize();
        if (!target.startsWith(root) || !target.getFileName().toString().endsWith(".tktrap"))
            throw new IOException("Invalid blueprint library entry");
        Files.deleteIfExists(target);
    }
}
