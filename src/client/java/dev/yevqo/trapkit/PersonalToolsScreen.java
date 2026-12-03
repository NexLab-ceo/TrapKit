package dev.yevqo.trapkit;

import dev.yevqo.trapkit.data.PersonalToolsStore;
import dev.yevqo.trapkit.data.RouteRuntime;
import dev.yevqo.trapkit.data.ExplorerRuntime;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Functional local-first screens for the remaining personal toolkit modules. */
public final class PersonalToolsScreen extends Screen {
    public enum Mode { NOTES, ROUTES, EXPLORER, INVENTORY }

    private final Mode mode;
    private EditBox titleInput;
    private EditBox bodyInput;
    private EditBox reminderInput;
    private String message = "";
    private List<String> summaryCache = List.of();

    public PersonalToolsScreen(Mode mode) {
        super(Component.literal(switch (mode) {
            case NOTES -> "Notes & Reminders";
            case ROUTES -> "Route Planner";
            case EXPLORER -> "World Explorer";
            case INVENTORY -> "Inventory Assistant";
        }));
        this.mode = mode;
    }

    @Override
    protected void init() {
        if (mode == Mode.ROUTES) RouteRuntime.reload();
        if (mode == Mode.EXPLORER) ExplorerRuntime.reload();
        int center = this.width / 2;
        if (mode == Mode.NOTES) {
            titleInput = new EditBox(this.font, center - 170, 62, 340, 20, Component.literal("Title"));
            titleInput.setMaxLength(80);
            titleInput.setHint(Component.literal("Note title"));
            bodyInput = new EditBox(this.font, center - 170, 88, 340, 42, Component.literal("Note"));
            bodyInput.setMaxLength(1000);
            bodyInput.setHint(Component.literal("Write a note or reminder"));
            reminderInput = new EditBox(this.font, center - 170, 136, 100, 20, Component.literal("Minutes"));
            reminderInput.setMaxLength(6);
            reminderInput.setValue("0");
            addRenderableWidget(titleInput);
            addRenderableWidget(bodyInput);
            addRenderableWidget(reminderInput);
            addRenderableWidget(Button.builder(Component.literal("Save note"), button -> saveNote())
                    .bounds(center - 170, 164, 110, 22).build());
            addRenderableWidget(Button.builder(Component.literal("Delete latest"), button -> deleteLatestNote())
                    .bounds(center - 55, 164, 115, 22).build());
        } else if (mode == Mode.ROUTES) {
            titleInput = new EditBox(this.font, center - 170, 62, 230, 20, Component.literal("Route name"));
            titleInput.setMaxLength(80);
            titleInput.setHint(Component.literal("Route name"));
            addRenderableWidget(titleInput);
            addRenderableWidget(Button.builder(Component.literal("Create route"), button -> createRoute())
                    .bounds(center + 66, 62, 104, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Add current position"), button -> addRoutePoint())
                    .bounds(center - 170, 88, 170, 22).build());
            addRenderableWidget(Button.builder(Component.literal("Next point reached"), button -> {
                RouteRuntime.advance();
                message = "Route progress updated";
            }).bounds(center + 5, 88, 165, 22).build());
            try {
                int routeY = 118;
                for (PersonalToolsStore.Route route : PersonalToolsStore.routes()) {
                    if (routeY > this.height - 65) break;
                    addRenderableWidget(Button.builder(Component.literal(
                            (RouteRuntime.active().map(active -> active.id().equals(route.id())).orElse(false) ? "▶ " : "")
                                    + route.name() + " • " + route.points().size() + " points"),
                            button -> {
                                RouteRuntime.select(route.id());
                                this.minecraft.setScreen(new PersonalToolsScreen(Mode.ROUTES));
                            }).bounds(center - 170, routeY, 250, 20).build());
                    addRenderableWidget(Button.builder(Component.literal("Delete"), button -> {
                        try {
                            PersonalToolsStore.deleteRoute(route.id());
                            RouteRuntime.select("");
                            this.minecraft.setScreen(new PersonalToolsScreen(Mode.ROUTES));
                        } catch (IOException exception) {
                            message = exception.getMessage();
                        }
                    }).bounds(center + 85, routeY, 85, 20).build());
                    routeY += 23;
                }
            } catch (IOException exception) {
                message = exception.getMessage();
            }
        } else if (mode == Mode.EXPLORER) {
            addRenderableWidget(Button.builder(Component.literal("Record current location"), button -> recordVisit())
                    .bounds(center - 170, 62, 340, 22).build());
        } else {
            addRenderableWidget(Button.builder(Component.literal("Capture current inventory"), button -> captureInventory())
                    .bounds(center - 170, 62, 340, 22).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Back"), button ->
                this.minecraft.setScreen(new TrapKitScreen()))
                .bounds(center - 70, this.height - 34, 140, 20).build());
        refreshSummary();
    }

    private void deleteLatestNote() {
        try {
            var notes = PersonalToolsStore.notes();
            if (notes.isEmpty()) {
                message = "No notes to delete";
                return;
            }
            PersonalToolsStore.deleteNote(notes.get(notes.size() - 1).id());
            message = "Latest note deleted";
            refreshSummary();
        } catch (IOException exception) {
            message = exception.getMessage();
        }
    }

    private void saveNote() {
        try {
            String title = titleInput.getValue().isBlank() ? "Note" : titleInput.getValue().trim();
            int minutes = Math.max(0, Integer.parseInt(reminderInput.getValue().isBlank() ? "0" : reminderInput.getValue()));
            long remindAt = minutes == 0 ? 0L : System.currentTimeMillis() + minutes * 60_000L;
            PersonalToolsStore.addNote(title, bodyInput.getValue(), remindAt);
            message = "Saved locally";
            bodyInput.setValue("");
            refreshSummary();
        } catch (NumberFormatException exception) {
            message = "Reminder minutes must be a number";
        } catch (IOException exception) {
            message = exception.getMessage();
        }
    }

    private void createRoute() {
        try {
            PersonalToolsStore.Route route = PersonalToolsStore.createRoute(
                    titleInput.getValue().isBlank() ? "Route" : titleInput.getValue().trim());
            RouteRuntime.select(route.id());
            message = "Route created";
            refreshSummary();
        } catch (IOException exception) {
            message = exception.getMessage();
        }
    }

    private void addRoutePoint() {
        if (this.minecraft.player == null || this.minecraft.level == null) {
            message = "Join a world first";
            return;
        }
        try {
            List<PersonalToolsStore.Route> routes = PersonalToolsStore.routes();
            PersonalToolsStore.Route route;
            route = RouteRuntime.active().orElseGet(() ->
                    routes.isEmpty() ? null : routes.get(routes.size() - 1));
            if (route == null) {
                route = PersonalToolsStore.createRoute("Route");
                RouteRuntime.select(route.id());
            }
            var pos = this.minecraft.player.blockPosition();
            PersonalToolsStore.addRoutePoint(route.id(), new PersonalToolsStore.RoutePoint(
                    this.minecraft.level.dimension().identifier().toString(),
                    pos.getX(), pos.getY(), pos.getZ(), "Point " + (route.points().size() + 1)));
            RouteRuntime.select(route.id());
            message = "Position added to " + route.name();
            refreshSummary();
        } catch (IOException exception) {
            message = exception.getMessage();
        }
    }

    private void recordVisit() {
        if (this.minecraft.player == null || this.minecraft.level == null) {
            message = "Join a world first";
            return;
        }
        var pos = this.minecraft.player.blockPosition();
        try {
            PersonalToolsStore.addVisit(new PersonalToolsStore.Visit(
                    this.minecraft.level.dimension().identifier().toString(),
                    pos.getX(), pos.getY(), pos.getZ(), "Visited location", Instant.now().toString()));
            ExplorerRuntime.reload();
            message = "Location recorded";
            refreshSummary();
        } catch (IOException exception) {
            message = exception.getMessage();
        }
    }

    private void captureInventory() {
        if (this.minecraft.player == null) {
            message = "Join a world first";
            return;
        }
        List<PersonalToolsStore.ItemEntry> items = new ArrayList<>();
        var inventory = this.minecraft.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) continue;
            items.add(new PersonalToolsStore.ItemEntry("Slot " + i,
                    BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
                    stack.getCount(), stack.getDamageValue(), stack.getMaxDamage()));
        }
        try {
            PersonalToolsStore.addEquipmentSet(new PersonalToolsStore.EquipmentSet(
                    UUID.randomUUID().toString(), "Inventory snapshot", items, Instant.now().toString()));
            message = "Captured " + items.size() + " occupied slots";
            refreshSummary();
        } catch (IOException exception) {
            message = exception.getMessage();
        }
    }

    private void refreshSummary() {
        try {
            summaryCache = switch (mode) {
                case NOTES -> {
                    var notes = PersonalToolsStore.notes();
                    yield notes.stream().skip(Math.max(0, notes.size() - 6))
                            .map(n -> n.title() + (n.remindAt() > 0
                                    ? " • reminder " + Instant.ofEpochMilli(n.remindAt()) : ""))
                            .toList();
                }
                case ROUTES -> PersonalToolsStore.routes().stream()
                        .map(r -> r.name() + " • " + r.points().size() + " points").toList();
                case EXPLORER -> PersonalToolsStore.visits().stream().limit(8)
                        .map(v -> v.label() + " • " + v.x() + " " + v.y() + " " + v.z()
                                + " • " + v.dimension()).toList();
                case INVENTORY -> {
                    List<String> lines = new ArrayList<>();
                    var sets = PersonalToolsStore.equipmentSets();
                    if (!sets.isEmpty()) {
                        var latest = sets.get(0);
                        lines.add(latest.name() + " • " + latest.items().size() + " occupied slots");
                        for (var item : latest.items()) {
                            String durability = item.maxDamage() > 0
                                    ? " • " + Math.max(0, 100 - item.damage() * 100 / item.maxDamage()) + "% durability" : "";
                            lines.add(item.slot() + ": " + item.item() + " ×" + item.count() + durability);
                        }
                    }
                    yield lines;
                }
            };
        } catch (IOException exception) {
            message = exception.getMessage();
            summaryCache = List.of();
        }
    }

    private List<String> summaryLines() {
        return summaryCache;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        TrapKitUi.drawBackdrop(graphics, this.width, this.height);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 28, 0xFFF2F4F8);
        int y = mode == Mode.NOTES ? 198 : 122;
        for (String line : summaryLines()) {
            if (y > this.height - 55) break;
            graphics.drawString(this.font, line, this.width / 2 - 170, y, 0xFFD5DCE6, false);
            y += 14;
        }
        if (!message.isBlank()) graphics.drawCenteredString(this.font, message,
                this.width / 2, this.height - 55, 0xFF9FC7FF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
