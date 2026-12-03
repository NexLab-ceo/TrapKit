package dev.yevqo.trapkit;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Honest placeholder screen for modules whose full implementation is in progress. */
public final class TrapKitModuleScreen extends Screen {
    private final String moduleName;
    private final String description;

    public TrapKitModuleScreen(String moduleName, String description) {
        super(Component.literal(moduleName));
        this.moduleName = moduleName;
        this.description = description;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Back to TrapKit"), button ->
                this.minecraft.setScreen(new TrapKitScreen())
        ).bounds(this.width / 2 - 75, this.height - 38, 150, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, Component.literal(moduleName),
                this.width / 2, 48, 0xFFF2F4F8);
        graphics.drawCenteredString(this.font, Component.literal(description),
                this.width / 2, 70, 0xFFB7C0CC);
        graphics.drawCenteredString(this.font, Component.literal("Module implementation in progress"),
                this.width / 2, 102, 0xFFFFC66D);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
