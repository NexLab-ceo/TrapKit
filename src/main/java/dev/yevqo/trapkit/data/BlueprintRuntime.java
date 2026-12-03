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

    public static void rotateModel() {
        if (active == null) return;
        java.util.List<BlueprintModel.BlueprintBlock> blocks = active.blocks().stream()
                .map(b -> new BlueprintModel.BlueprintBlock(active.sizeZ() - 1 - b.z(),
                        b.y(), b.x(), b.state())).toList();
        active = new BlueprintModel(active.name(), active.sizeZ(), active.sizeY(), active.sizeX(), blocks);
    }

    public static void mirrorModel() {
        if (active == null) return;
        java.util.List<BlueprintModel.BlueprintBlock> blocks = active.blocks().stream()
                .map(b -> new BlueprintModel.BlueprintBlock(active.sizeX() - 1 - b.x(),
                        b.y(), b.z(), b.state())).toList();
        active = new BlueprintModel(active.name(), active.sizeX(), active.sizeY(), active.sizeZ(), blocks);
    }
}
