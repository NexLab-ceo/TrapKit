package dev.yevqo.trapkit.data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Local trap metadata with an unrestricted list of points and checklist items. */
public final class TrapRecord {
    private final UUID id = UUID.randomUUID();
    private String name;
    private TrapType type;
    private TrapStatus status = TrapStatus.NEEDS_CHECK;
    private String description = "";
    private Instant lastChecked;
    private final List<TrapPoint> points = new ArrayList<>();
    private final List<String> checklist = new ArrayList<>();

    public TrapRecord(String name, TrapType type) {
        this.name = Objects.requireNonNullElse(name, "Untitled trap");
        this.type = Objects.requireNonNullElse(type, TrapType.CUSTOM);
    }
    public UUID id() { return id; }
    public String name() { return name; }
    public void setName(String v) { name = Objects.requireNonNullElse(v, "Untitled trap"); }
    public TrapType type() { return type; }
    public void setType(TrapType v) { type = Objects.requireNonNull(v); }
    public TrapStatus status() { return status; }
    public void setStatus(TrapStatus v) { status = Objects.requireNonNull(v); }
    public String description() { return description; }
    public void setDescription(String v) { description = Objects.requireNonNullElse(v, ""); }
    public Instant lastChecked() { return lastChecked; }
    public void markChecked() { lastChecked = Instant.now(); }
    public List<TrapPoint> points() { return points; }
    public List<String> checklist() { return checklist; }
}
