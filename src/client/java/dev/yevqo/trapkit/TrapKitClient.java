package dev.yevqo.trapkit;

import com.mojang.blaze3d.platform.InputConstants;
import dev.yevqo.trapkit.data.WaypointRuntime;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client-only entrypoint: no server installation is required. */
public final class TrapKitClient implements ClientModInitializer {
    public static final String MOD_ID = "trapkit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main")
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
        WaypointRuntime.reload();
        WaypointHud.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            WaypointWorldMarkers.submit();
            while (OPEN_MENU.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new TrapKitScreen());
                }
            }
        });
        LOGGER.info("TrapKit initialized for Minecraft 1.21.11");
    }
}
