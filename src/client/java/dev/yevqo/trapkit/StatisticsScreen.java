package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.BlockMarkerStore;
import dev.yevqo.trapkit.data.PersonalToolsStore;
import dev.yevqo.trapkit.data.TrapRecord;
import dev.yevqo.trapkit.data.TrapStore;
import dev.yevqo.trapkit.data.WaypointRuntime;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Local statistics across the user's current TrapKit data. */
public final class StatisticsScreen extends Screen {
    private List<String> lines = List.of();
    private String error = "";

    public StatisticsScreen() { super(Component.literal("TrapKit Statistics")); }

    @Override
    protected void init() {
        WaypointRuntime.reload();
        try {
            List<String> result = new ArrayList<>();
            int profileCount = WaypointRuntime.profiles().size();
            int waypointCount = WaypointRuntime.profiles().stream().mapToInt(p -> p.waypoints().size()).sum();
            result.add("Waypoint profiles: " + profileCount);
            result.add("Imported waypoints: " + waypointCount);
            result.add("Manual block markers: " + BlockMarkerStore.load().size());

            List<TrapRecord> traps = TrapStore.load();
            result.add("Trap records: " + traps.size());
            for (var status : dev.yevqo.trapkit.data.TrapStatus.values()) {
                long count = traps.stream().filter(t -> t.status() == status).count();
                result.add("  " + status + ": " + count);
            }

            result.add("Saved routes: " + PersonalToolsStore.routes().size());
            result.add("Exploration visits: " + PersonalToolsStore.visits().size());
            result.add("Notes and reminders: " + PersonalToolsStore.notes().size());
            result.add("Inventory snapshots: " + PersonalToolsStore.equipmentSets().size());
            lines = List.copyOf(result);
        } catch (IOException exception) {
            error = exception.getMessage();
            lines = List.of();
        }

        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new TrapKitScreen()))
                .bounds(this.width / 2 - 70, this.height - 38, 140, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 28, 0xFFF2F4F8);
        int y = 70;
        for (String line : lines) {
            graphics.drawString(this.font, line, this.width / 2 - 150, y, 0xFFD5DCE6, false);
            y += 20;
        }
        if (!error.isBlank()) graphics.drawCenteredString(this.font, error,
                this.width / 2, this.height - 62, 0xFFFF7777);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
