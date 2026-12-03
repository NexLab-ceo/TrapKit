package dev.yevqo.trapkit.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BlueprintStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private BlueprintStore() {}

    public static BlueprintModel read(Path path) throws IOException {
        BlueprintModel model = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), BlueprintModel.class);
        if (model == null || model.blocks() == null) throw new IOException("Invalid .tktrap blueprint");
        if ((long) model.sizeX() * model.sizeY() * model.sizeZ() > 2_000_000L)
            throw new IOException("Blueprint is too large");
        return model;
    }

    public static void write(Path path, BlueprintModel model) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.writeString(path, GSON.toJson(model), StandardCharsets.UTF_8);
    }
}
