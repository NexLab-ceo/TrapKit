package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.WWaypointsFolderScanner;
import dev.yevqo.trapkit.data.WaypointProfileStore;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Folder-based wWaypoints import wizard with profile preview. */
public final class WWaypointsImportScreen extends Screen {
    private EditBox folderField;
    private EditBox dimensionField;
    private final List<WWaypointsFolderScanner.SourceFile> discovered = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();
    private String status = "Choose the wwaypoints folder, then scan.";
    private int importedCount;

    public WWaypointsImportScreen() {
        super(Component.literal("Import wWaypoints"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        folderField = new EditBox(this.font, center - 190, 62, 380, 20,
                Component.literal("wWaypoints folder"));
        folderField.setMaxLength(1024);
        folderField.setValue("D:/PrismLauncher/instances/26.3/minecraft/wwaypoints");
        addRenderableWidget(folderField);

        dimensionField = new EditBox(this.font, center - 190, 105, 220, 20,
                Component.literal("Dimension"));
        dimensionField.setMaxLength(128);
        dimensionField.setValue("minecraft:overworld");
        addRenderableWidget(dimensionField);

        addRenderableWidget(Button.builder(Component.literal("Scan folder"), button -> scan())
                .bounds(center + 40, 105, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Import all profiles"), button -> importAll())
                .bounds(center - 190, this.height - 66, 185, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new TrapKitScreen()))
                .bounds(center + 5, this.height - 66, 185, 22).build());
    }

    private void scan() {
        discovered.clear();
        messages.clear();
        importedCount = 0;
        try {
            WWaypointsFolderScanner.ScanResult result =
                    WWaypointsFolderScanner.scan(Path.of(folderField.getValue().trim()));
            discovered.addAll(result.discovered());
            messages.addAll(result.warnings());
            status = "Found " + discovered.size() + " separate profile(s).";
        } catch (Exception exception) {
            status = "Scan failed: " + safeMessage(exception);
        }
    }

    private void importAll() {
        if (discovered.isEmpty()) {
            status = "Nothing to import. Scan a folder first.";
            return;
        }
        int success = 0;
        for (WWaypointsFolderScanner.SourceFile source : discovered) {
            try {
                WaypointProfileStore.Profile profile =
                        WaypointProfileStore.importFile(source, dimensionField.getValue().trim());
                success++;
                messages.add("Imported " + profile.name() + ": " + profile.waypoints().size() + " waypoint(s)");
            } catch (Exception exception) {
                messages.add("Failed " + source.file().getFileName() + ": " + safeMessage(exception));
            }
        }
        importedCount += success;
        status = "Imported " + success + " of " + discovered.size() + " profile(s).";
    }

    private static String safeMessage(Exception exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? exception.getClass().getSimpleName() : message;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 24, 0xFFF2F4F8);
        graphics.drawString(this.font, "Folder containing Worlds/ and server folders", this.width / 2 - 190, 48, 0xFFB7C0CC);
        graphics.drawString(this.font, "Dimension ID for imported coordinates", this.width / 2 - 190, 91, 0xFFB7C0CC);
        graphics.drawString(this.font, status, this.width / 2 - 190, 137, 0xFFFFFFFF);

        int y = 154;
        int shown = 0;
        for (WWaypointsFolderScanner.SourceFile source : discovered) {
            if (shown++ >= 7) break;
            graphics.drawString(this.font,
                    source.scope() + "  •  " + source.file().getFileName(),
                    this.width / 2 - 190, y, 0xFF9FC7FF);
            y += 14;
        }
        if (discovered.size() > 7) {
            graphics.drawString(this.font, "... and " + (discovered.size() - 7) + " more",
                    this.width / 2 - 190, y, 0xFF9AA4B2);
            y += 14;
        }
        int remaining = Math.max(0, this.height - 92 - y);
        int maxMessages = Math.min(5, remaining / 12);
        for (int i = 0; i < Math.min(messages.size(), maxMessages); i++) {
            graphics.drawString(this.font, messages.get(messages.size() - maxMessages + i),
                    this.width / 2 - 190, y + i * 12, 0xFFFFC66D, false);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
