package dev.yevqo.trapkit.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BlueprintStore {
    public static final String SCHEMA = "trapkit.blueprint";
    public static final int FORMAT = 1;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private BlueprintStore() {}

    public static BlueprintModel read(Path path) throws IOException {
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) throw new IOException("Invalid .tktrap document");
            JsonObject root = parsed.getAsJsonObject();
            BlueprintModel model;
            if (root.has("schema")) {
                if (!SCHEMA.equals(root.get("schema").getAsString()))
                    throw new IOException("Unsupported .tktrap schema");
                int format = root.has("format") ? root.get("format").getAsInt() : -1;
                if (format != FORMAT) throw new IOException("Unsupported .tktrap format " + format);
                JsonElement data = root.get("blueprint");
                if (data == null || !data.isJsonObject()) throw new IOException("Missing blueprint payload");
                model = GSON.fromJson(data, BlueprintModel.class);
            } else {
                // Read early development JSON files for backward compatibility.
                model = GSON.fromJson(root, BlueprintModel.class);
            }
            if (model == null || model.blocks() == null) throw new IOException("Invalid .tktrap blueprint");
            if ((long) model.sizeX() * model.sizeY() * model.sizeZ() > 2_000_000L)
                throw new IOException("Blueprint is too large");
            return model;
        } catch (RuntimeException exception) {
            throw new IOException("Cannot read .tktrap: " + exception.getMessage(), exception);
        }
    }

    public static void write(Path path, BlueprintModel model) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        JsonObject root = new JsonObject();
        root.addProperty("schema", SCHEMA);
        root.addProperty("format", FORMAT);
        root.add("blueprint", GSON.toJsonTree(model));
        Files.writeString(path, GSON.toJson(root), StandardCharsets.UTF_8);
    }
}
