package dev.yevqo.trapkit;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.HashSet;
import java.util.Set;

/** Periodically warns about damaged equipment without modifying inventory contents. */
public final class InventoryAssistantRuntime {
    private static int ticks;
    private static final Set<String> WARNED = new HashSet<>();
    private InventoryAssistantRuntime() {}

    public static void tick(Minecraft client) {
        if (++ticks % 100 != 0 || client.player == null) return;
        var inventory = client.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var stack = inventory.getItem(i);
            if (stack.isEmpty() || stack.getMaxDamage() <= 0) continue;
            int remaining = stack.getMaxDamage() - stack.getDamageValue();
            if (remaining > Math.max(1, stack.getMaxDamage() / 5)) continue;
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            String warningKey = i + ":" + id;
            if (WARNED.add(warningKey)) {
                client.player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "TrapKit: low durability — " + stack.getHoverName().getString()
                                + " (" + Math.max(0, remaining) + " durability left)"), false);
            }
        }
    }
}
