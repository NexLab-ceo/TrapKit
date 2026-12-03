package dev.yevqo.trapkit;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Unified TrapKit dashboard, opened with K by default. */
public final class TrapKitScreen extends Screen {
    private static final String[][] MODULES = {
            {"Waypoints", "Custom markers, folders and block highlights"},
            {"Trap Manager", "Trap records, statuses and multi-point plans"},
            {"Blueprint Studio", "3D schematics and Litematica import"},
            {"Route Planner", "Observation and escape route planning"},
            {"World Explorer", "Exploration history and map markers"},
            {"Inventory Assistant", "Equipment and durability reminders"},
            {"Notes & Reminders", "Local notes, timers and reminders"}
    };

    public TrapKitScreen() {
        super(Component.literal("TrapKit"));
    }

    @Override
    protected void init() {
        int buttonWidth = 142;
        int gap = 12;
        int totalWidth = buttonWidth * 2 + gap;
        int left = (this.width - totalWidth) / 2;
        int top = Math.max(64, this.height / 2 - 100);

        for (int i = 0; i < MODULES.length; i++) {
            final int index = i;
            int column = i % 2;
            int row = i / 2;
            int x = left + column * (buttonWidth + gap);
            int y = top + row * 30;
            String name = MODULES[i][0];
            addRenderableWidget(Button.builder(Component.literal(name), button -> {
                if (index == 0) this.minecraft.setScreen(new WaypointProfilesScreen());
                else if (index == 1) this.minecraft.setScreen(new TrapManagerScreen());
                else if (index == 2) this.minecraft.setScreen(new BlueprintStudioScreen());
                else if (index == 3) this.minecraft.setScreen(new PersonalToolsScreen(PersonalToolsScreen.Mode.ROUTES));
                else if (index == 4) this.minecraft.setScreen(new PersonalToolsScreen(PersonalToolsScreen.Mode.EXPLORER));
                else if (index == 5) this.minecraft.setScreen(new PersonalToolsScreen(PersonalToolsScreen.Mode.INVENTORY));
                else if (index == 6) this.minecraft.setScreen(new PersonalToolsScreen(PersonalToolsScreen.Mode.NOTES));
            }).bounds(x, y, buttonWidth, 22).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Settings"), button ->
                this.minecraft.setScreen(new TrapKitSettingsScreen()))
                .bounds(this.width / 2 - 190, this.height - 62, 90, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Import wWaypoints"), button ->
                this.minecraft.setScreen(new WWaypointsImportScreen()))
                .bounds(this.width / 2 - 90, this.height - 62, 180, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Stats"), button ->
                this.minecraft.setScreen(new StatisticsScreen()))
                .bounds(this.width / 2 + 95, this.height - 62, 95, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(this.width / 2 - 70, this.height - 34, 140, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 28, 0xFFF2F4F8);
        graphics.drawCenteredString(this.font,
                Component.literal("Client-side toolkit  •  Minecraft 1.21.11"),
                this.width / 2, 43, 0xFF9AA4B2);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
