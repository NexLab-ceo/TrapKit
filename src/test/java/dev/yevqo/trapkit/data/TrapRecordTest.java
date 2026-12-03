package dev.yevqo.trapkit.data;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrapRecordTest {
    @Test
    void persistsPointsChecklistStatusAndInspectionHistory() {
        TrapRecord original = new TrapRecord("Entrance trap", TrapType.PISTON);
        original.setStatus(TrapStatus.READY);
        original.setDescription("Check the hidden trigger");
        original.points().add(new TrapPoint(null, "Trigger", "minecraft:overworld", 10, 64, -5, ""));
        original.checklist().add("Test trigger");
        original.toggleChecklist(0);
        original.markChecked();

        TrapRecord loaded = new Gson().fromJson(new Gson().toJson(original), TrapRecord.class);
        assertEquals(original.id(), loaded.id());
        assertEquals(TrapType.PISTON, loaded.type());
        assertEquals(TrapStatus.READY, loaded.status());
        assertEquals(1, loaded.points().size());
        assertTrue(loaded.isChecklistCompleted(0));
        assertEquals(1, loaded.checkHistory().size());
        assertNotNull(loaded.lastChecked());
    }
}
