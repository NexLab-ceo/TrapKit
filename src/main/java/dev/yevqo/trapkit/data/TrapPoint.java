package dev.yevqo.trapkit.data;

import java.util.Objects;
import java.util.UUID;

/** A named coordinate; a trap can contain an unlimited number of points. */
public record TrapPoint(UUID id, String name, String dimension, int x, int y, int z, String notes) {
    public TrapPoint {
        id = Objects.requireNonNullElseGet(id, UUID::randomUUID);
        name = Objects.requireNonNullElse(name, "Point");
        dimension = Objects.requireNonNullElse(dimension, "minecraft:overworld");
        notes = Objects.requireNonNullElse(notes, "");
    }
}
