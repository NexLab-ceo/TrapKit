package dev.yevqo.trapkit.data;

import java.util.Objects;
import java.util.UUID;

public record Waypoint(UUID id, String name, String dimension, double x, double y, double z,
                       int argb, String icon, String folder) {
    public Waypoint {
        id = Objects.requireNonNullElseGet(id, UUID::randomUUID);
        name = Objects.requireNonNullElse(name, "Waypoint");
        dimension = Objects.requireNonNullElse(dimension, "minecraft:overworld");
        icon = Objects.requireNonNullElse(icon, "pin");
        folder = Objects.requireNonNullElse(folder, "General");
    }
}
