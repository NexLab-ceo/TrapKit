package dev.yevqo.trapkit;

import com.mojang.blaze3d.platform.InputConstants;
import dev.yevqo.trapkit.data.BlockMarker;
import dev.yevqo.trapkit.data.BlockMarkerStore;
import dev.yevqo.trapkit.data.BlueprintRuntime;
import dev.yevqo.trapkit.data.WaypointRuntime;
import dev.yevqo.trapkit.data.TrapKitConfig;
import dev.yevqo.trapkit.data.ExplorerRuntime;
import dev.yevqo.trapkit.data.RouteRuntime;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client-only entrypoint: no server installation is required. */
public final class TrapKitClient implements ClientModInitializer {
    public static final String MOD_ID = "trapkit";
    private static String lastProfileIdentity = "";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main")
    );

    private static final KeyMapping MARK_BLOCK = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.trapkit.mark_block", InputConstants.Type.KEYSYM,
                    InputConstants.KEY_M, CATEGORY)
    );

    private static final KeyMapping SELECTION_POS1 = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.trapkit.selection_pos1", InputConstants.Type.KEYSYM,
                    InputConstants.KEY_J, CATEGORY)
    );

    private static final KeyMapping SELECTION_POS2 = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.trapkit.selection_pos2", InputConstants.Type.KEYSYM,
                    InputConstants.KEY_L, CATEGORY)
    );

    private static final KeyMapping OPEN_MENU = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.trapkit.open_menu",
                    InputConstants.Type.KEYSYM,
                    InputConstants.KEY_K,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        TrapKitConfig.load();
        WaypointRuntime.reload();
        RouteRuntime.reload();
        ExplorerRuntime.reload();
        WaypointWorldMarkers.reloadManualMarkers();
        WaypointHud.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            String identity = null;
            if (client.getCurrentServer() != null) {
                identity = client.getCurrentServer().ip;
            } else if (client.getSingleplayerServer() != null) {
                identity = client.getSingleplayerServer().getWorldData().getLevelName();
            }
            if (identity == null) {
                lastProfileIdentity = "";
            } else if (!identity.equals(lastProfileIdentity)) {
                WaypointRuntime.selectForIdentity(identity);
                lastProfileIdentity = identity;
            }
            ReminderRuntime.tick(client);
            InventoryAssistantRuntime.tick(client);
            AutoBlockHighlight.tick();
            WaypointWorldMarkers.submit();
            while (client.screen == null && SELECTION_POS1.consumeClick()) {
                if (client.level != null && client.hitResult instanceof BlockHitResult hit) {
                    BlockPos pos = hit.getBlockPos();
                    BlueprintRuntime.setSelectionStart(pos.getX(), pos.getY(), pos.getZ(),
                            client.level.dimension().identifier().toString());
                    if (client.player != null) client.player.displayClientMessage(
                            net.minecraft.network.chat.Component.literal("TrapKit: selection point 1 set at " + pos), false);
                }
            }
            while (client.screen == null && SELECTION_POS2.consumeClick()) {
                if (client.level != null && client.hitResult instanceof BlockHitResult hit) {
                    BlockPos pos = hit.getBlockPos();
                    BlueprintRuntime.setSelectionEnd(pos.getX(), pos.getY(), pos.getZ(),
                            client.level.dimension().identifier().toString());
                    if (client.player != null) client.player.displayClientMessage(
                            net.minecraft.network.chat.Component.literal("TrapKit: selection point 2 set at " + pos), false);
                }
            }
            while (client.screen == null && MARK_BLOCK.consumeClick()) {
                if (client.player != null && client.level != null
                        && client.hitResult instanceof BlockHitResult hit) {
                    BlockPos pos = hit.getBlockPos();
                    try {
                        BlockMarkerStore.add(new BlockMarker(null,
                                net.minecraft.core.registries.BuiltInRegistries.BLOCK
                                        .getKey(client.level.getBlockState(pos).getBlock()).toString(),
                                client.level.dimension().identifier().toString(),
                                pos.getX(), pos.getY(), pos.getZ(), 0xFF55D6FF,
                                BlockMarker.HighlightStyle.OUTLINE));
                        WaypointWorldMarkers.reloadManualMarkers();
                        LOGGER.info("Saved block marker at {}", pos);
                    } catch (java.io.IOException exception) {
                        LOGGER.error("Could not save block marker", exception);
                    }
                }
            }
            while (OPEN_MENU.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new TrapKitScreen());
                }
            }
        });
        LOGGER.info("TrapKit initialized for Minecraft 1.21.11");
    }
}
