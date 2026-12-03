package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.TrapRecord;
import dev.yevqo.trapkit.data.TrapStatus;
import dev.yevqo.trapkit.data.TrapStore;
import dev.yevqo.trapkit.data.TrapType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.List;

/** Local trap manager with persistent records and status controls. */
public final class TrapManagerScreen extends Screen {
    private String error = "";

    public TrapManagerScreen() {
        super(Component.literal("Trap Manager"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int y = 72;
        List<TrapRecord> traps;
        try {
            traps = TrapStore.load();
        } catch (IOException exception) {
            error = exception.getMessage();
            traps = List.of();
        }

        for (TrapRecord trap : traps) {
            if (y > this.height - 105) break;
            String label = trap.name() + "  •  " + trap.type() + "  •  " + trap.status()
                    + "  •  " + trap.points().size() + " points";
            addRenderableWidget(Button.builder(Component.literal(label), button -> this.minecraft.setScreen(new TrapEditorScreen(trap)))
                    .bounds(center - 190, y, 380, 22).build());
            y += 27;
        }

        addRenderableWidget(Button.builder(Component.literal("+ New lava trap"), button -> {
            try {
                TrapRecord created = TrapStore.create("New trap", TrapType.LAVA);
                this.minecraft.setScreen(new TrapEditorScreen(created));
            } catch (IOException exception) {
                error = exception.getMessage();
            }
        }).bounds(center - 190, this.height - 92, 120, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Add current position"), button -> addCurrentPosition())
                .bounds(center - 62, this.height - 92, 145, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new TrapKitScreen()))
                .bounds(center + 89, this.height - 92, 101, 22).build());
    }

    private void cycleStatus(TrapRecord trap) {
        TrapStatus[] statuses = TrapStatus.values();
        trap.setStatus(statuses[(trap.status().ordinal() + 1) % statuses.length]);
        try {
            TrapStore.update(trap);
            this.minecraft.setScreen(new TrapManagerScreen());
        } catch (IOException exception) {
            error = exception.getMessage();
        }
    }

    private void addCurrentPosition() {
        if (this.minecraft.player == null || this.minecraft.level == null) return;
        try {
            List<TrapRecord> traps = TrapStore.load();
            if (traps.isEmpty()) {
                TrapRecord trap = TrapStore.create("New trap", TrapType.LAVA);
                traps = TrapStore.load();
                trap = traps.get(traps.size() - 1);
                trap.points().add(currentPoint());
                TrapStore.update(trap);
            } else {
                TrapRecord trap = traps.get(traps.size() - 1);
                trap.points().add(currentPoint());
                TrapStore.update(trap);
            }
            this.minecraft.setScreen(new TrapManagerScreen());
        } catch (IOException exception) {
            error = exception.getMessage();
        }
    }

    private dev.yevqo.trapkit.data.TrapPoint currentPoint() {
        var player = this.minecraft.player;
        return new dev.yevqo.trapkit.data.TrapPoint(null, "Current position",
                this.minecraft.level.dimension().identifier().toString(),
                player.blockPosition().getX(), player.blockPosition().getY(),
                player.blockPosition().getZ(), "");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 28, 0xFFF2F4F8);
        graphics.drawCenteredString(this.font, "Click a trap to cycle its status", this.width / 2,
                48, 0xFF9AA4B2);
        if (!error.isBlank()) graphics.drawCenteredString(this.font, error, this.width / 2,
                this.height - 118, 0xFFFF7777);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
