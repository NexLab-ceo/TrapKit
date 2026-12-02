package dev.yevqo.trapkit;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client-only entrypoint: no server installation is required. */
public final class TrapKitClient implements ClientModInitializer {
    public static final String MOD_ID = "trapkit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("TrapKit initialized for Minecraft 1.21.11");
    }
}
