package dev.yevqo.trapkit.data;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LitematicCodecTest {
    @TempDir Path temp;

    @Test
    void exportsAndReimportsBlockPaletteAndCoordinates() throws Exception {
        BlueprintModel source = new BlueprintModel("Test", 4, 3, 2, List.of(
                new BlueprintModel.BlueprintBlock(0, 0, 0, "minecraft:stone"),
                new BlueprintModel.BlueprintBlock(3, 2, 1, "minecraft:oak_planks"),
                new BlueprintModel.BlueprintBlock(1, 1, 0, "minecraft:oak_log[axis=y]")
        ));
        Path file = temp.resolve("roundtrip.litematic");
        LitematicCodec.write(file, source);
        BlueprintModel loaded = LitematicCodec.read(file);

        assertEquals(4, loaded.sizeX());
        assertEquals(3, loaded.sizeY());
        assertEquals(2, loaded.sizeZ());
        assertEquals(3, loaded.blocks().size());
        assertTrue(loaded.blocks().stream().anyMatch(b -> b.x() == 3 && b.y() == 2
                && b.z() == 1 && b.state().equals("minecraft:oak_planks")));
        assertTrue(loaded.blocks().stream().anyMatch(b -> b.state().equals("minecraft:oak_log[axis=y]")));
    }
}
