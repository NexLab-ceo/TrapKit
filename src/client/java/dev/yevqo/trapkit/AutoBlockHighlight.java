package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.TrapKitConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;

import java.util.Set;

/** Lightweight periodic scan for common interactable trap components; pistons are explicitly excluded. */
public final class AutoBlockHighlight {
    private static final Set<String> TOKENS = Set.of(
            "lever", "button", "pressure_plate", "tripwire_hook", "tripwire",
            "trapdoor", "door", "chest", "trapped_chest", "barrel",
            "sign", "hanging_sign", "dispenser", "dropper", "hopper"
    );
    private static int ticks;
    private AutoBlockHighlight() {}

    public static void tick() {
        if (++ticks % 10 != 0) return;
        TrapKitConfig config = TrapKitConfig.get();
        if (!config.autoBlockHighlight) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;

        int range = config.autoHighlightRange;
        BlockPos center = client.player.blockPosition();
        int rendered = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-range, -range, -range), center.offset(range, range, range))) {
            if (rendered >= 100) break;
            var state = client.level.getBlockState(pos);
            String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
            if (id.contains("piston")) continue;
            boolean matches = TOKENS.stream().anyMatch(token -> id.equals(token) || id.endsWith("_" + token)
                    || id.startsWith(token + "_"));
            if (!matches) continue;
            int color = 0xFF53C8FF;
            var style = GizmoStyle.strokeAndFill(color, 1.5f, 0x2053C8FF);
            if (config.autoHighlightThroughWalls) {
                Gizmos.cuboid(new AABB(pos), style).setAlwaysOnTop();
            } else {
                Gizmos.cuboid(new AABB(pos), style);
            }
            rendered++;
        }
    }
}
