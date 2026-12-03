package dev.yevqo.trapkit.data;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BlueprintStoreTest {
    @TempDir Path temp;

    @Test
    void writesAndReadsTkTrapJson() throws Exception {
        BlueprintModel model = new BlueprintModel("Small build", 2, 2, 2,
                List.of(new BlueprintModel.BlueprintBlock(1, 1, 1, "minecraft:gold_block")));
        Path file = temp.resolve("test.tktrap");
        BlueprintStore.write(file, model);
        BlueprintModel loaded = BlueprintStore.read(file);
        assertEquals(model.name(), loaded.name());
        assertEquals(model.blocks(), loaded.blocks());
    }
}
