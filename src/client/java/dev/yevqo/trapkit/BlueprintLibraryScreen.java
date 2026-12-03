package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.BlueprintLibraryStore;
import dev.yevqo.trapkit.data.BlueprintRuntime;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.List;

/** Browse, load and remove user-saved .tktrap blueprints. */
public final class BlueprintLibraryScreen extends Screen {
    private String message = "";
    public BlueprintLibraryScreen() { super(Component.literal("Blueprint Library")); }

    @Override
    protected void init() {
        int center = this.width / 2;
        try {
            int y = 66;
            for (var entry : BlueprintLibraryStore.list()) {
                if (y > this.height - 70) break;
                addRenderableWidget(Button.builder(Component.literal(
                        entry.name() + " • " + entry.blockCount() + " blocks"),
                        button -> {
                            try {
                                BlueprintRuntime.set(BlueprintLibraryStore.load(entry.fileName()));
                                this.minecraft.setScreen(new BlueprintStudioScreen());
                            } catch (IOException exception) {
                                message = exception.getMessage();
                            }
                        }).bounds(center - 185, y, 275, 22).build());
                addRenderableWidget(Button.builder(Component.literal("Delete"), button -> {
                    try {
                        BlueprintLibraryStore.delete(entry.fileName());
                        this.minecraft.setScreen(new BlueprintLibraryScreen());
                    } catch (IOException exception) {
                        message = exception.getMessage();
                    }
                }).bounds(center + 95, y, 90, 22).build());
                y += 26;
            }
        } catch (IOException exception) {
            message = exception.getMessage();
        }
        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new BlueprintStudioScreen()))
                .bounds(center - 70, this.height - 38, 140, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 28, 0xFFF2F4F8);
        if (!message.isBlank()) graphics.drawCenteredString(this.font, message,
                this.width / 2, this.height - 62, 0xFFFF7777);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
