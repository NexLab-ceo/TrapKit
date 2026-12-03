package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.WaypointProfileStore;
import dev.yevqo.trapkit.data.WaypointProfileStore.Profile;
import dev.yevqo.trapkit.data.WWaypointsImporter;
import dev.yevqo.trapkit.data.WaypointRuntime;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/** Create and remove custom waypoints inside the currently selected isolated profile. */
public final class WaypointEditorScreen extends Screen {
    private final String profileKey;
    private EditBox nameInput;
    private EditBox colorInput;
    private String message = "";

    public WaypointEditorScreen(String profileKey) {
        super(Component.literal("Waypoint Editor"));
        this.profileKey = profileKey;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        nameInput = new EditBox(this.font, center - 180, 56, 220, 20, Component.literal("Name"));
        nameInput.setMaxLength(80);
        nameInput.setHint(Component.literal("Waypoint name"));
        colorInput = new EditBox(this.font, center + 48, 56, 132, 20, Component.literal("Color"));
        colorInput.setMaxLength(9);
        colorInput.setValue("#55D6FF");
        addRenderableWidget(nameInput);
        addRenderableWidget(colorInput);
        addRenderableWidget(Button.builder(Component.literal("Add current position"), button -> addCurrentPosition())
                .bounds(center - 180, 82, 180, 22).build());
        var profile = WaypointRuntime.profiles().stream()
                .filter(p -> p.key().equals(profileKey)).findFirst().orElse(null);
        if (profile != null) {
            int rowY = 112;
            for (var point : profile.waypoints()) {
                if (rowY > this.height - 60) break;
                if (point.locked()) { rowY += 20; continue; }
                var pointId = point.id();
                addRenderableWidget(Button.builder(Component.literal("Delete: " + point.name()), button -> {
                    try {
                        WaypointProfileStore.deleteWaypoint(profileKey, pointId);
                        WaypointRuntime.reload();
                        this.minecraft.setScreen(new WaypointEditorScreen(profileKey));
                    } catch (IOException exception) {
                        message = exception.getMessage();
                    }
                }).bounds(center - 180, rowY, 360, 18).build());
                rowY += 20;
            }
        }
        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new WaypointProfilesScreen()))
                .bounds(center + 70, this.height - 34, 110, 20).build());
    }

    private void addCurrentPosition() {
        if (this.minecraft.player == null || this.minecraft.level == null) {
            message = "Join a world first";
            return;
        }
        try {
            String raw = colorInput.getValue().trim().replace("#", "");
            long parsed = Long.parseLong(raw, 16);
            int argb = raw.length() == 8 ? (int) parsed : 0xFF000000 | (int) parsed;
            var player = this.minecraft.player;
            String dimension = this.minecraft.level.dimension().identifier().toString();
            WWaypointsImporter.ImportedWaypoint waypoint = new WWaypointsImporter.ImportedWaypoint(
                    UUID.randomUUID(), nameInput.getValue().isBlank() ? "Waypoint" : nameInput.getValue().trim(),
                    dimension, player.getX(), player.getY(), player.getZ(), argb,
                    "minecraft:grass_block", "Custom", "", "both", false, false, false,
                    "", false, List.of(new WWaypointsImporter.Box(0, 0, 0, 1, 1, 1)));
            WaypointProfileStore.addWaypoint(profileKey, waypoint);
            WaypointRuntime.reload();
            nameInput.setValue("");
            message = "Waypoint added";
        } catch (NumberFormatException exception) {
            message = "Use HEX color: #RRGGBB or #AARRGGBB";
        } catch (IOException exception) {
            message = exception.getMessage();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 27, 0xFFF2F4F8);
        Profile profile = WaypointRuntime.profiles().stream()
                .filter(p -> p.key().equals(profileKey)).findFirst().orElse(null);
        int y = 120;
        if (profile != null) {
            graphics.drawString(this.font, profile.name() + " • " + profile.waypoints().size() + " points",
                    this.width / 2 - 180, 108, 0xFF9FC7FF);
            for (var point : profile.waypoints()) {
                if (y > this.height - 60) break;
                graphics.drawString(this.font, point.name() + " • " + Math.round(point.x()) + " "
                        + Math.round(point.y()) + " " + Math.round(point.z()), this.width / 2 - 180, y,
                        point.argb(), false);
                y += 14;
            }
        }
        if (!message.isBlank()) graphics.drawCenteredString(this.font, message,
                this.width / 2, this.height - 52, 0xFF9FC7FF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
