package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.WaypointRuntime;
import dev.yevqo.trapkit.data.WaypointProfileStore;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Profile selector and import overview for wWaypoints data. */
public final class WaypointProfilesScreen extends Screen {
    public WaypointProfilesScreen() {
        super(Component.literal("Waypoint Profiles"));
    }

    @Override
    protected void init() {
        WaypointRuntime.reload();
        int center = this.width / 2;
        int y = 78;
        int shown = 0;
        for (WaypointProfileStore.Profile profile : WaypointRuntime.profiles()) {
            if (shown++ >= 6) break;
            String key = profile.key();
            String label = profile.name() + "  (" + profile.waypoints().size() + ")";
            addRenderableWidget(Button.builder(Component.literal(label), button -> {
                WaypointRuntime.select(key);
                this.minecraft.setScreen(new WaypointProfilesScreen());
            }).bounds(center - 170, y, 340, 22).build());
            y += 27;
        }
        addRenderableWidget(Button.builder(Component.literal("Create current world/server profile"), button -> createCurrentProfile())
                .bounds(center - 170, this.height - 124, 340, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Reload profiles"), button ->
            this.minecraft.setScreen(new WaypointProfilesScreen()))
            .bounds(center - 170, this.height - 68, 165, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Import wWaypoints"), button ->
                this.minecraft.setScreen(new WWaypointsImportScreen()))
                .bounds(center + 5, this.height - 68, 165, 22).build());
        WaypointRuntime.activeProfile().ifPresent(profile ->
                addRenderableWidget(Button.builder(Component.literal("Manage points"), button ->
                        this.minecraft.setScreen(new WaypointEditorScreen(profile.key())))
                        .bounds(center - 170, this.height - 96, 165, 22).build()));
        addRenderableWidget(Button.builder(Component.literal("Block markers"), button ->
                this.minecraft.setScreen(new BlockMarkersScreen()))
                .bounds(center + 5, this.height - 96, 165, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new TrapKitScreen()))
                .bounds(center - 70, this.height - 38, 140, 22).build());
    }

    private void createCurrentProfile() {
        if (this.minecraft.player == null || this.minecraft.level == null) return;
        String identity;
        String key;
        String prefix;
        if (this.minecraft.getCurrentServer() != null) {
            identity = this.minecraft.getCurrentServer().ip;
            prefix = "Servers/";
        } else if (this.minecraft.getSingleplayerServer() != null) {
            identity = this.minecraft.getSingleplayerServer().getWorldData().getLevelName();
            prefix = "Worlds/";
        } else {
            identity = "Local";
            prefix = "Worlds/";
        }
        String safeName = identity.trim().replaceAll("[<>:\\\"/\\\\|?*]", "_");
        key = prefix + safeName;
        try {
            WaypointProfileStore.createEmptyProfile(key, identity,
                    this.minecraft.level.dimension().identifier().toString());
            WaypointRuntime.reload();
            WaypointRuntime.select(key);
            this.minecraft.setScreen(new WaypointEditorScreen(key));
        } catch (java.io.IOException | IllegalArgumentException exception) {
            this.minecraft.setScreen(new WaypointProfilesScreen());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 28, 0xFFF2F4F8);
        var active = WaypointRuntime.activeProfile();
        graphics.drawCenteredString(this.font,
                Component.literal(active.map(p -> "Active: " + p.name()).orElse("No active profile")),
                this.width / 2, 49, 0xFF9FC7FF);
        graphics.drawCenteredString(this.font,
                Component.literal("Profiles are isolated by their source folder"),
                this.width / 2, 63, 0xFF9AA4B2);
        if (!WaypointRuntime.lastError().isBlank()) {
            graphics.drawCenteredString(this.font, Component.literal(WaypointRuntime.lastError()),
                    this.width / 2, this.height - 88, 0xFFFF7777);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
