package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.BlockMarker;
import dev.yevqo.trapkit.data.BlockMarkerStore;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.List;

/** Local management screen for manually saved block markers. */
public final class BlockMarkersScreen extends Screen {
    private String error = "";

    public BlockMarkersScreen() {
        super(Component.literal("Block Markers"));
    }

    @Override
    protected void init() {
        List<BlockMarker> markers;
        try {
            markers = BlockMarkerStore.load();
        } catch (IOException exception) {
            error = exception.getMessage();
            markers = List.of();
        }

        int y = 66;
        int center = this.width / 2;
        for (BlockMarker marker : markers) {
            if (y > this.height - 70) break;
            String label = marker.name() + "  [" + marker.x() + ", " + marker.y() + ", " + marker.z()
                    + "]  •  " + marker.style();
            addRenderableWidget(Button.builder(Component.literal(label), button -> {
                var styles = BlockMarker.HighlightStyle.values();
                var next = styles[(marker.style().ordinal() + 1) % styles.length];
                try {
                    BlockMarkerStore.add(new BlockMarker(marker.id(), marker.name(), marker.dimension(),
                            marker.x(), marker.y(), marker.z(), marker.argb(), next));
                    WaypointWorldMarkers.reloadManualMarkers();
                    this.minecraft.setScreen(new BlockMarkersScreen());
                } catch (IOException exception) {
                    error = exception.getMessage();
                }
            }).bounds(center - 185, y, 250, 22).build());
            addRenderableWidget(Button.builder(Component.literal("Delete"), button -> {
                try {
                    BlockMarkerStore.delete(marker.id());
                    WaypointWorldMarkers.reloadManualMarkers();
                    this.minecraft.setScreen(new BlockMarkersScreen());
                } catch (IOException exception) {
                    error = exception.getMessage();
                }
            }).bounds(center + 70, y, 115, 22).build());
            y += 26;
        }

        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new WaypointProfilesScreen()))
                .bounds(center - 70, this.height - 38, 140, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 28, 0xFFF2F4F8);
        graphics.drawCenteredString(this.font, "Click a marker to cycle style • M adds a marker • Delete removes it", this.width / 2,
                47, 0xFF9AA4B2);
        if (!error.isBlank()) graphics.drawCenteredString(this.font, error, this.width / 2,
                this.height - 62, 0xFFFF7777);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
