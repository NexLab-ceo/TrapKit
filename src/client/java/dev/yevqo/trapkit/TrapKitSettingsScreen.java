package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.TrapKitConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Settings for HUD, automatic interactable highlighting and marker rendering. */
public final class TrapKitSettingsScreen extends Screen {
    private String message = "";
    public TrapKitSettingsScreen() { super(Component.literal("TrapKit Settings")); }

    @Override
    protected void init() {
        int center = this.width / 2;
        var config = TrapKitConfig.get();
        addRenderableWidget(Button.builder(Component.literal("Auto block highlighting: " + (config.autoBlockHighlight ? "ON" : "OFF")),
                button -> change(() -> config.autoBlockHighlight = !config.autoBlockHighlight))
                .bounds(center - 170, 70, 340, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Waypoint HUD: " + (config.waypointHud ? "ON" : "OFF")),
                button -> change(() -> config.waypointHud = !config.waypointHud))
                .bounds(center - 170, 98, 340, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Auto highlight through walls: " + (config.autoHighlightThroughWalls ? "ON" : "OFF")),
                button -> change(() -> config.autoHighlightThroughWalls = !config.autoHighlightThroughWalls))
                .bounds(center - 170, 126, 340, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Highlight range: " + config.autoHighlightRange + " blocks"),
                button -> {
                    config.autoHighlightRange = config.autoHighlightRange >= 16 ? 4 : config.autoHighlightRange + 4;
                    change(() -> {});
                }).bounds(center - 170, 154, 340, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Route markers: " + (config.showRouteMarkers ? "ON" : "OFF")),
                button -> change(() -> config.showRouteMarkers = !config.showRouteMarkers))
                .bounds(center - 170, 182, 340, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new TrapKitScreen()))
                .bounds(center - 70, this.height - 38, 140, 22).build());
    }

    private void change(Runnable action) {
        action.run();
        try { TrapKitConfig.save(); }
        catch (java.io.IOException exception) { message = exception.getMessage(); }
        this.minecraft.setScreen(new TrapKitSettingsScreen());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 28, 0xFFF2F4F8);
        graphics.drawCenteredString(this.font, "Pistons are never highlighted automatically",
                this.width / 2, 48, 0xFF9AA4B2);
        if (!message.isBlank()) graphics.drawCenteredString(this.font, message, this.width / 2,
                this.height - 62, 0xFFFF7777);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
