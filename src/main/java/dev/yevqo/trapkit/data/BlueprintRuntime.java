package dev.yevqo.trapkit.data;

public final class BlueprintRuntime {
    private static BlueprintModel active;
    private static boolean ghostPreview;
    private static int layer = -1;
    private static int[] selectionStart;
    private static int[] selectionEnd;
    private static String selectionDimension = "";
    private BlueprintRuntime() {}

    public static void set(BlueprintModel model) {
        active = model;
        layer = -1;
    }
    public static BlueprintModel activeModel() { return active; }
    public static java.util.Optional<BlueprintModel> active() { return java.util.Optional.ofNullable(active); }
    public static boolean ghostPreview() { return ghostPreview; }
    public static void toggleGhostPreview() { ghostPreview = !ghostPreview; }
    public static int layer() { return layer; }
    public static void setLayer(int value) { layer = value; }
    public static void setSelectionStart(int x, int y, int z, String dimension) {
        selectionStart = new int[]{x,y,z};
        selectionDimension = dimension;
    }
    public static void setSelectionEnd(int x, int y, int z, String dimension) {
        selectionEnd = new int[]{x,y,z};
        selectionDimension = dimension;
    }
    public static boolean hasSelection() { return selectionStart != null && selectionEnd != null; }
    public static int[] selectionStart() { return selectionStart == null ? null : selectionStart.clone(); }
    public static int[] selectionEnd() { return selectionEnd == null ? null : selectionEnd.clone(); }
    public static String selectionDimension() { return selectionDimension; }
    public static void clearSelection() { selectionStart = null; selectionEnd = null; selectionDimension = ""; }
}
