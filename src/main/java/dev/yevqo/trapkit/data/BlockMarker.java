package dev.yevqo.trapkit.data;

import java.util.Objects;
import java.util.UUID;

/** Manually selected client-side marker. Automatic piston highlighting is excluded. */
public record BlockMarker(UUID id, String name, String dimension, int x, int y, int z,
                          int argb, HighlightStyle style) {
    public BlockMarker {
        id = Objects.requireNonNullElseGet(id, UUID::randomUUID);
        name = Objects.requireNonNullElse(name, "Block marker");
        dimension = Objects.requireNonNullElse(dimension, "minecraft:overworld");
        style = Objects.requireNonNullElse(style, HighlightStyle.OUTLINE);
    }
    public enum HighlightStyle { OUTLINE, FILLED, PULSE, BEAM, LABEL }
}
