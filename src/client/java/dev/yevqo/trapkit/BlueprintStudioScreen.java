package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.BlueprintModel;
import dev.yevqo.trapkit.data.BlueprintLibraryStore;
import dev.yevqo.trapkit.data.BlueprintRuntime;
import dev.yevqo.trapkit.data.BlueprintStore;
import dev.yevqo.trapkit.data.LitematicCodec;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;

/** Blueprint library and lightweight isometric preview with non-destructive ghost rendering. */
public final class BlueprintStudioScreen extends Screen {
    private EditBox pathInput;
    private String message = "";
    private static int rotation;
    private static float zoom = 1.0f;

    public BlueprintStudioScreen() {
        super(Component.literal("Blueprint Studio"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        pathInput = new EditBox(this.font, center - 190, 52, 380, 20, Component.literal("File path"));
        pathInput.setMaxLength(512);
        pathInput.setHint(Component.literal("Absolute path to .tktrap or .litematic"));
        addRenderableWidget(pathInput);
        addRenderableWidget(Button.builder(Component.literal("Import"), button -> importFile())
                .bounds(center - 190, 78, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Export .tktrap"), button -> exportTkTrap())
                .bounds(center - 115, 78, 110, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Export .litematic"), button -> exportLitematic())
                .bounds(center, 78, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("View rotate"), button -> rotation = (rotation + 1) % 4)
                .bounds(center + 125, 78, 65, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Capture region (J / L)"), button -> captureSelection())
                .bounds(center - 190, 104, 185, 20).build());
        addRenderableWidget(Button.builder(Component.literal("New empty blueprint"), button -> {
            BlueprintRuntime.set(new BlueprintModel("Untitled blueprint", 1, 1, 1, java.util.List.of()));
            message = "Created empty blueprint";
        }).bounds(center + 5, 104, 185, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Rotate model 90°"), button -> {
            BlueprintRuntime.rotateModel();
            message = "Model rotated";
        }).bounds(center - 190, 130, 185, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Mirror model"), button -> {
            BlueprintRuntime.mirrorModel();
            message = "Model mirrored";
        }).bounds(center + 5, 130, 185, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Save to library"), button -> saveToLibrary())
                .bounds(center - 190, 156, 185, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Open library"), button ->
                this.minecraft.setScreen(new BlueprintLibraryScreen()))
                .bounds(center + 5, 156, 185, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Zoom −"), button -> zoom = Math.max(0.5f, zoom - 0.25f))
                .bounds(center - 190, this.height - 90, 85, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Zoom +"), button -> zoom = Math.min(2.5f, zoom + 0.25f))
                .bounds(center - 100, this.height - 90, 85, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Ghost preview: " + (BlueprintRuntime.ghostPreview() ? "ON" : "OFF")),
                button -> {
                    BlueprintRuntime.toggleGhostPreview();
                    this.minecraft.setScreen(new BlueprintStudioScreen());
                }).bounds(center - 190, this.height - 62, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Layer: " + (BlueprintRuntime.layer() < 0 ? "All" : BlueprintRuntime.layer())),
                button -> {
                    int next = BlueprintRuntime.layer() + 1;
                    int max = BlueprintRuntime.active().map(BlueprintModel::sizeY).orElse(1);
                    BlueprintRuntime.setLayer(next >= max ? -1 : next);
                    this.minecraft.setScreen(new BlueprintStudioScreen());
                }).bounds(center - 40, this.height - 62, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new TrapKitScreen()))
                .bounds(center + 65, this.height - 62, 125, 20).build());
    }

    private void captureSelection() {
        if (this.minecraft.level == null) {
            message = "Join a world first";
            return;
        }
        if (!BlueprintRuntime.hasSelection()) {
            message = "Set corners with J and L while aiming at blocks";
            return;
        }
        if (!BlueprintRuntime.selectionDimension().equals(this.minecraft.level.dimension().identifier().toString())) {
            message = "Selection belongs to another dimension";
            return;
        }
        int[] a = BlueprintRuntime.selectionStart();
        int[] b = BlueprintRuntime.selectionEnd();
        int minX = Math.min(a[0], b[0]), minY = Math.min(a[1], b[1]), minZ = Math.min(a[2], b[2]);
        int sizeX = Math.abs(a[0] - b[0]) + 1;
        int sizeY = Math.abs(a[1] - b[1]) + 1;
        int sizeZ = Math.abs(a[2] - b[2]) + 1;
        long volume = (long) sizeX * sizeY * sizeZ;
        if (volume > 250_000L) {
            message = "Selection is too large (maximum 250,000 blocks)";
            return;
        }
        java.util.List<BlueprintModel.BlueprintBlock> blocks = new java.util.ArrayList<>();
        for (int y = 0; y < sizeY; y++) {
            for (int z = 0; z < sizeZ; z++) {
                for (int x = 0; x < sizeX; x++) {
                    var state = this.minecraft.level.getBlockState(new net.minecraft.core.BlockPos(
                            minX + x, minY + y, minZ + z));
                    if (state.isAir()) continue;
                    String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                            .getKey(state.getBlock()).toString();
                    String stateText = state.toString();
                    int propertiesStart = stateText.indexOf('[');
                    if (propertiesStart >= 0 && stateText.endsWith("]")) {
                        id += stateText.substring(propertiesStart);
                    }
                    blocks.add(new BlueprintModel.BlueprintBlock(x, y, z, id));
                }
            }
        }
        BlueprintRuntime.set(new BlueprintModel("Captured selection", sizeX, sizeY, sizeZ, blocks));
        message = "Captured " + blocks.size() + " blocks";
    }

    private void saveToLibrary() {
        BlueprintRuntime.active().ifPresentOrElse(model -> {
            try {
                var entry = BlueprintLibraryStore.save(model);
                message = "Saved to library: " + entry.fileName();
            } catch (IOException exception) {
                message = "Library save failed: " + exception.getMessage();
            }
        }, () -> message = "Load or create a blueprint first");
    }

    private void importFile() {
        try {
            Path path = Path.of(pathInput.getValue().trim());
            BlueprintModel model = path.toString().toLowerCase().endsWith(".litematic")
                    ? LitematicCodec.read(path) : BlueprintStore.read(path);
            BlueprintRuntime.set(model);
            message = "Loaded " + model.name() + " • " + model.blocks().size() + " blocks";
        } catch (Exception exception) {
            message = "Import failed: " + exception.getMessage();
        }
    }

    private void exportTkTrap() {
        BlueprintRuntime.active().ifPresentOrElse(model -> {
            try {
                Path path = Path.of(pathInput.getValue().trim());
                if (!path.toString().toLowerCase().endsWith(".tktrap"))
                    path = Path.of(path.toString() + ".tktrap");
                BlueprintStore.write(path, model);
                message = "Exported " + path;
            } catch (Exception exception) {
                message = "Export failed: " + exception.getMessage();
            }
        }, () -> message = "Load or create a blueprint first");
    }

    private void exportLitematic() {
        BlueprintRuntime.active().ifPresentOrElse(model -> {
            try {
                Path path = Path.of(pathInput.getValue().trim());
                if (!path.toString().toLowerCase().endsWith(".litematic"))
                    path = Path.of(path.toString() + ".litematic");
                LitematicCodec.write(path, model);
                message = "Exported " + path;
            } catch (Exception exception) {
                message = "Export failed: " + exception.getMessage();
            }
        }, () -> message = "Load or create a blueprint first");
    }

    private static int colorFor(String state) {
        int hash = state.hashCode();
        return 0xFF000000 | (0x606060 + (hash & 0x5F5F5F));
    }

    private void drawDiamond(GuiGraphics g, int cx, int cy, int radius, int color) {
        for (int dy = -radius; dy <= radius; dy++) {
            int half = radius - Math.abs(dy);
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    private void drawCube(GuiGraphics g, int sx, int sy, int size, int color) {
        int half = Math.max(2, size / 2);
        drawDiamond(g, sx, sy, half, color);
        g.fill(sx - half, sy + 1, sx, sy + size, (color & 0xFF000000) | ((color >> 1) & 0x007F7F7F));
        g.fill(sx, sy + 1, sx + half, sy + size, (color & 0xFF000000) | ((color >> 2) & 0x003F3F3F));
        g.fill(sx - half, sy, sx + half + 1, sy + 1, 0xFF20252D);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 25, 0xFFF2F4F8);
        var active = BlueprintRuntime.active();
        if (active.isPresent()) {
            BlueprintModel model = active.get();
            graphics.drawString(this.font, model.name() + " • " + model.sizeX() + "×" + model.sizeY()
                    + "×" + model.sizeZ() + " • " + model.blocks().size() + " blocks",
                    this.width / 2 - 190, 182, 0xFF9FC7FF);
            int scale = Math.max(3, Math.round(Math.max(5, Math.min(12, 180 / Math.max(1,
                    Math.max(model.sizeX(), Math.max(model.sizeY(), model.sizeZ()))))) * zoom));
            int centerX = this.width / 2;
            int centerY = 290;
            var blocks = model.blocks().stream()
                    .filter(b -> BlueprintRuntime.layer() < 0 || b.y() == BlueprintRuntime.layer())
                    .sorted(Comparator.comparingInt(b -> b.x() + b.z() + b.y()))
                    .toList();
            int rendered = 0;
            for (var block : blocks) {
                if (rendered++ > 900) break;
                int x = block.x();
                int z = block.z();
                for (int i = 0; i < rotation; i++) {
                    int oldX = x;
                    x = model.sizeZ() - 1 - z;
                    z = oldX;
                }
                int sx = centerX + (x - z) * scale;
                int sy = centerY + (x + z) * scale / 2 - block.y() * scale;
                if (sx < 8 || sx > this.width - 8 || sy < 125 || sy > this.height - 90) continue;
                drawCube(graphics, sx, sy, scale, colorFor(block.state()));
            }
            var materials = model.blocks().stream()
                    .collect(java.util.stream.Collectors.groupingBy(BlueprintModel.BlueprintBlock::state,
                            java.util.stream.Collectors.counting()));
            String materialSummary = materials.entrySet().stream()
                    .sorted(java.util.Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(3).map(entry -> entry.getKey() + " ×" + entry.getValue())
                    .collect(java.util.stream.Collectors.joining("  •  "));
            graphics.drawString(this.font, "Materials: " + materialSummary,
                    this.width / 2 - 190, this.height - 130, 0xFF9AA4B2);
            graphics.drawString(this.font, "Preview cap: 900 blocks • rotate changes camera • layer filters Y",
                    this.width / 2 - 190, this.height - 110, 0xFF9AA4B2);
        } else {
            graphics.drawCenteredString(this.font, "No blueprint loaded", this.width / 2, 190, 0xFF9AA4B2);
            graphics.drawCenteredString(this.font, "Import a .tktrap / .litematic file or capture a region with J and L",
                    this.width / 2, 207, 0xFF9AA4B2);
        }
        if (!message.isBlank()) graphics.drawCenteredString(this.font, message,
                this.width / 2, this.height - 40, 0xFF9FC7FF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
