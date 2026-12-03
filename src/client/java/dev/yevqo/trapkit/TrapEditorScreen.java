package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.TrapPoint;
import dev.yevqo.trapkit.data.TrapRecord;
import dev.yevqo.trapkit.data.TrapStatus;
import dev.yevqo.trapkit.data.TrapStore;
import dev.yevqo.trapkit.data.TrapType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;

/** Editable local trap record, including unlimited named coordinate points and checklist entries. */
public final class TrapEditorScreen extends Screen {
    private final TrapRecord trap;
    private EditBox nameInput;
    private EditBox descriptionInput;
    private EditBox pointNameInput;
    private EditBox checklistInput;
    private String message = "";

    public TrapEditorScreen(TrapRecord trap) {
        super(Component.literal("Edit Trap"));
        this.trap = trap;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 190;
        nameInput = new EditBox(this.font, left, 55, 230, 20, Component.literal("Name"));
        nameInput.setMaxLength(80);
        nameInput.setValue(trap.name());
        descriptionInput = new EditBox(this.font, left, 81, 370, 34, Component.literal("Description"));
        descriptionInput.setMaxLength(500);
        descriptionInput.setValue(trap.description());
        pointNameInput = new EditBox(this.font, left, 139, 230, 20, Component.literal("Point name"));
        pointNameInput.setMaxLength(80);
        pointNameInput.setHint(Component.literal("Point name"));
        checklistInput = new EditBox(this.font, left, 191, 230, 20, Component.literal("Checklist item"));
        checklistInput.setMaxLength(120);
        checklistInput.setHint(Component.literal("Checklist item"));

        addRenderableWidget(nameInput);
        addRenderableWidget(descriptionInput);
        addRenderableWidget(pointNameInput);
        addRenderableWidget(checklistInput);

        addRenderableWidget(Button.builder(Component.literal("Type: " + trap.type()), button -> {
            TrapType[] values = TrapType.values();
            trap.setType(values[(trap.type().ordinal() + 1) % values.length]);
            refresh();
        }).bounds(left + 240, 55, 130, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Status: " + trap.status()), button -> {
            TrapStatus[] values = TrapStatus.values();
            trap.setStatus(values[(trap.status().ordinal() + 1) % values.length]);
            refresh();
        }).bounds(left + 240, 81, 130, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Add current position"), button -> addPoint())
                .bounds(left, 165, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Add checklist"), button -> addChecklist())
                .bounds(left + 240, 191, 130, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Mark checked now"), button -> {
            trap.markChecked();
            save();
        }).bounds(left + 155, 165, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Save"), button -> save())
                .bounds(left, this.height - 34, 90, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Delete"), button -> {
            try {
                TrapStore.delete(trap.id());
                this.minecraft.setScreen(new TrapManagerScreen());
            } catch (IOException exception) {
                message = exception.getMessage();
            }
        }).bounds(left + 100, this.height - 34, 90, 20).build());
        int checklistY = 236 + Math.min(trap.points().size(), 5) * 12;
        for (int i = 0; i < trap.checklist().size(); i++) {
            if (checklistY > this.height - 60) break;
            final int itemIndex = i;
            String prefix = trap.isChecklistCompleted(i) ? "✓ " : "□ ";
            addRenderableWidget(Button.builder(Component.literal(prefix + trap.checklist().get(i)), button -> {
                trap.toggleChecklist(itemIndex);
                refresh();
            }).bounds(left, checklistY, 370, 18).build());
            checklistY += 20;
        }
        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new TrapManagerScreen()))
                .bounds(left + 280, this.height - 34, 90, 20).build());
    }

    private void addPoint() {
        if (this.minecraft.player == null || this.minecraft.level == null) {
            message = "Join a world first";
            return;
        }
        var pos = this.minecraft.player.blockPosition();
        String label = pointNameInput.getValue().isBlank()
                ? "Point " + (trap.points().size() + 1) : pointNameInput.getValue().trim();
        trap.points().add(new TrapPoint(null, label,
                this.minecraft.level.dimension().identifier().toString(),
                pos.getX(), pos.getY(), pos.getZ(), ""));
        pointNameInput.setValue("");
        save();
    }

    private void addChecklist() {
        if (!checklistInput.getValue().isBlank()) {
            trap.checklist().add(checklistInput.getValue().trim());
            checklistInput.setValue("");
            save();
        }
    }

    private void save() {
        trap.setName(nameInput.getValue().isBlank() ? "Untitled trap" : nameInput.getValue().trim());
        trap.setDescription(descriptionInput.getValue());
        try {
            TrapStore.update(trap);
            message = "Saved";
        } catch (IOException exception) {
            message = exception.getMessage();
        }
    }

    private void refresh() {
        save();
        this.minecraft.setScreen(new TrapEditorScreen(trap));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 25, 0xFFF2F4F8);
        int y = 222;
        graphics.drawString(this.font, "Points (" + trap.points().size() + ")", this.width / 2 - 190, y, 0xFF9FC7FF);
        y += 14;
        for (TrapPoint point : trap.points()) {
            if (y > this.height - 78) break;
            graphics.drawString(this.font, point.name() + " • " + point.x() + " " + point.y() + " " + point.z()
                    + " • " + point.dimension(), this.width / 2 - 190, y, 0xFFD5DCE6, false);
            y += 12;
        }
        y += 4;
        graphics.drawString(this.font, "Checklist (" + trap.checklist().size() + ")", this.width / 2 - 190, y, 0xFF9FC7FF);
        y += 14;
        for (String item : trap.checklist()) {
            if (y > this.height - 55) break;
            graphics.drawString(this.font, "• " + item, this.width / 2 - 190, y, 0xFFD5DCE6, false);
            y += 12;
        }
        if (trap.lastChecked() != null) {
            graphics.drawString(this.font, "Inspections: " + trap.checkHistory().size()
                    + " • Last checked: " + trap.lastChecked(), this.width / 2 - 190,
                    this.height - 55, 0xFF9AA4B2);
        }
        if (!message.isBlank()) graphics.drawCenteredString(this.font, message, this.width / 2,
                this.height - 55, 0xFF9FC7FF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
