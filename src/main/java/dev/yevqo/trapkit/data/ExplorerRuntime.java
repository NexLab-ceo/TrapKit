package dev.yevqo.trapkit.data;

import java.io.IOException;
import java.util.List;

public final class ExplorerRuntime {
    private static List<PersonalToolsStore.Visit> visits = List.of();
    private ExplorerRuntime() {}
    public static void reload() {
        try { visits = PersonalToolsStore.visits(); }
        catch (IOException ignored) { visits = List.of(); }
    }
    public static List<PersonalToolsStore.Visit> visits() { return visits; }
}
