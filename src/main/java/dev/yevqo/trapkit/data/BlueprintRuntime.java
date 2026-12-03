package dev.yevqo.trapkit.data;

import java.util.Optional;

public final class BlueprintRuntime {
    private static BlueprintModel active;
    private static boolean ghostPreview;
    private static int layer = -1;
    private BlueprintRuntime() {}

    public static void set(BlueprintModel model) {
        active = model;
        layer = -1;
    }
    public static Optional<BlueprintModel> active() { return Optional.ofNullable(active); }
    public static boolean ghostPreview() { return ghostPreview; }
    public static void toggleGhostPreview() { ghostPreview = !ghostPreview; }
    public static int layer() { return layer; }
    public static void setLayer(int value) { layer = value; }
}
