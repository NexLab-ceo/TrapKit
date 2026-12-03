package dev.yevqo.trapkit;

import net.minecraft.client.gui.GuiGraphics;

/** Shared restrained dark panel treatment for TrapKit screens. */
public final class TrapKitUi {
    private TrapKitUi() {}

    public static void drawBackdrop(GuiGraphics graphics, int width, int height) {
        graphics.fill(0, 0, width, height, 0xB9080B11);
        graphics.fill(8, 8, width - 8, height - 8, 0xF0121721);
        graphics.fill(8, 8, width - 8, 45, 0xFF182232);
        graphics.fill(8, 44, width - 8, 45, 0xFF385574);
        graphics.fill(8, 8, 9, height - 8, 0xFF29384B);
        graphics.fill(width - 9, 8, width - 8, height - 8, 0xFF29384B);
        graphics.fill(8, height - 9, width - 8, height - 8, 0xFF29384B);
    }
}
