package dev.yevqo.trapkit.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Independent reader for the public wWaypoints dimension JSON format.
 * This class only reads the file; it never edits or deletes the source.
 */
public final class WWaypointsImporter {
    private static final String SCHEMA = "wwaypoints.dimension";
    private static final int SUPPORTED_FORMAT = 10;

    private WWaypointsImporter() {}

    public record ImportedWaypoint(
            UUID id, String name, String dimension,
            double x, double y, double z, int argb, String icon,
            String folder, String group,
            String displayMode, boolean hidden, boolean locked,
            boolean renderThroughWalls, String labelPreset,
            boolean customizedLabel, List<Box> blockModelBoxes
    ) {}

    public record Box(double minX, double minY, double minZ,
                      double maxX, double maxY, double maxZ) {}

    public record ImportResult(List<ImportedWaypoint> waypoints, List<String> warnings) {
        public ImportResult {
            waypoints = List.copyOf(waypoints);
            warnings = List.copyOf(warnings);
        }
    }

    /**
     * @param file source .json file
     * @param dimensionId Minecraft dimension id, e.g. minecraft:overworld
     */
    public static ImportResult read(Path file, String dimensionId) throws IOException {
        String json = Files.readString(file, StandardCharsets.UTF_8);
        JsonElement parsed;
        try {
            parsed = JsonParser.parseString(json);
        } catch (RuntimeException exception) {
            throw new IOException("Invalid JSON in " + file.getFileName(), exception);
        }
        if (!parsed.isJsonObject()) throw new IOException("Expected a JSON object");
        JsonObject root = parsed.getAsJsonObject();

        String schema = string(root, "schema", "");
        if (!SCHEMA.equals(schema)) throw new IOException("Unsupported schema: " + schema);
        int format = integer(root, "format", -1);
        if (format != SUPPORTED_FORMAT) {
            throw new IOException("Unsupported wWaypoints format " + format + "; expected " + SUPPORTED_FORMAT);
        }
        JsonElement itemsElement = root.get("items");
        if (itemsElement == null || !itemsElement.isJsonArray()) {
            throw new IOException("Missing items array");
        }

        List<ImportedWaypoint> imported = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        JsonArray items = itemsElement.getAsJsonArray();
        for (int index = 0; index < items.size(); index++) {
            JsonElement itemElement = items.get(index);
            if (!itemElement.isJsonObject()) {
                warnings.add("Skipped item " + index + ": not an object");
                continue;
            }
            JsonObject item = itemElement.getAsJsonObject();
            if (!"waypoint".equals(string(item, "type", "waypoint"))) {
                warnings.add("Skipped item " + index + ": unsupported item type");
                continue;
            }
            try {
                JsonArray pos = array(item, "pos", 3);
                double x = pos.get(0).getAsDouble();
                double y = pos.get(1).getAsDouble();
                double z = pos.get(2).getAsDouble();

                JsonObject color = object(item, "color");
                int argb = hsvToArgb(number(color, "h", 0),
                        number(color, "s", 0), number(color, "v", 1));

                JsonObject display = object(item, "display");
                JsonObject properties = object(item, "properties");
                JsonObject label = object(item, "label");

                List<Box> boxes = new ArrayList<>();
                JsonObject shape = object(item, "blockModelShape");
                JsonArray boxArray = arrayOrEmpty(shape, "boxes");
                for (JsonElement boxElement : boxArray) {
                    if (!boxElement.isJsonObject()) continue;
                    JsonObject box = boxElement.getAsJsonObject();
                    boxes.add(new Box(number(box, "minX", 0), number(box, "minY", 0),
                            number(box, "minZ", 0), number(box, "maxX", 1),
                            number(box, "maxY", 1), number(box, "maxZ", 1)));
                }

                String rawId = string(item, "id", "");
                UUID id;
                try {
                    id = UUID.fromString(rawId);
                } catch (IllegalArgumentException ignored) {
                    id = UUID.nameUUIDFromBytes((file.toAbsolutePath() + "#" + index)
                            .getBytes(StandardCharsets.UTF_8));
                    warnings.add("Item " + index + " had an invalid UUID; generated a stable replacement");
                }

                imported.add(new ImportedWaypoint(
                        id, string(item, "name", ""), dimensionId,
                        x, y, z, argb, string(item, "icon", "minecraft:grass_block"),
                        string(item, "folder", "Imported"), string(item, "group", ""),
                        string(display, "mode", "both"),
                        bool(display, "hidden", false), bool(display, "locked", false),
                        bool(properties, "renderThroughWalls", false),
                        string(label, "preset", ""), bool(label, "customized", false),
                        List.copyOf(boxes)
                ));
            } catch (RuntimeException exception) {
                warnings.add("Skipped item " + index + ": invalid waypoint data");
            }
        }
        return new ImportResult(imported, warnings);
    }

    private static int hsvToArgb(double h, double s, double v) {
        float hue = (float) (h - Math.floor(h));
        float saturation = (float) clamp(s);
        float value = (float) clamp(v);
        double scaledHue = hue * 6.0;
        int sector = (int) Math.floor(scaledHue);
        double fraction = scaledHue - sector;
        double p = value * (1.0 - saturation);
        double q = value * (1.0 - saturation * fraction);
        double t = value * (1.0 - saturation * (1.0 - fraction));
        double red;
        double green;
        double blue;
        switch (sector % 6) {
            case 0 -> { red = value; green = t; blue = p; }
            case 1 -> { red = q; green = value; blue = p; }
            case 2 -> { red = p; green = value; blue = t; }
            case 3 -> { red = p; green = q; blue = value; }
            case 4 -> { red = t; green = p; blue = value; }
            default -> { red = value; green = p; blue = q; }
        }
        int r = (int) Math.round(red * 255.0);
        int g = (int) Math.round(green * 255.0);
        int b = (int) Math.round(blue * 255.0);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    private static String string(JsonObject object, String key, String fallback) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? fallback : value.getAsString();
    }

    private static int integer(JsonObject object, String key, int fallback) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? fallback : value.getAsInt();
    }

    private static double number(JsonObject object, String key, double fallback) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? fallback : value.getAsDouble();
    }

    private static boolean bool(JsonObject object, String key, boolean fallback) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? fallback : value.getAsBoolean();
    }

    private static JsonObject object(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
    }

    private static JsonArray array(JsonObject object, String key, int minimumSize) {
        JsonElement value = object.get(key);
        if (value == null || !value.isJsonArray() || value.getAsJsonArray().size() < minimumSize) {
            throw new IllegalArgumentException("Invalid array: " + key);
        }
        return value.getAsJsonArray();
    }

    private static JsonArray arrayOrEmpty(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonArray() ? value.getAsJsonArray() : new JsonArray();
    }
}
