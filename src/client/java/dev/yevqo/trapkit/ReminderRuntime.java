package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.PersonalToolsStore;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/** Emits each due local reminder once per client session. */
public final class ReminderRuntime {
    private static final Set<String> SHOWN = new HashSet<>();
    private static int ticks;
    private ReminderRuntime() {}

    public static void tick(net.minecraft.client.Minecraft client) {
        if (client.player == null || ++ticks % 20 != 0) return;
        try {
            long now = System.currentTimeMillis();
            for (PersonalToolsStore.Note note : PersonalToolsStore.notes()) {
                if (note.remindAt() > 0 && note.remindAt() <= now && SHOWN.add(note.id())) {
                    client.player.displayClientMessage(
                            Component.literal("TrapKit reminder: " + note.title()
                                    + (note.body().isBlank() ? "" : " — " + note.body())), false);
                }
            }
        } catch (IOException ignored) {
            // A damaged notes file must not interrupt the game tick.
        }
    }
}
