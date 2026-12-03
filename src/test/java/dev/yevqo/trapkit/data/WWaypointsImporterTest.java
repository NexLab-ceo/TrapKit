package dev.yevqo.trapkit.data;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WWaypointsImporterTest {
    @TempDir Path temp;

    @Test
    void importsFormatTenWaypointAndPreservesCoordinates() throws Exception {
        String json = """
                {
                  "schema":"wwaypoints.dimension",
                  "format":10,
                  "items":[{
                    "id":"98277a40-3995-4a37-8b39-671583e4bca2",
                    "type":"waypoint",
                    "name":"Base",
                    "pos":[-674,78,-266],
                    "color":{"h":0.55,"s":0.8,"v":1.0},
                    "icon":"minecraft:grass_block",
                    "display":{"mode":"both","hidden":false,"locked":false},
                    "properties":{"renderThroughWalls":false},
                    "label":{"preset":"preset","customized":false},
                    "blockModelShape":{"boxes":[{"minX":0,"minY":0,"minZ":0,"maxX":1,"maxY":1,"maxZ":1}]}
                  }]
                }
                """;
        Path file = temp.resolve("world.json");
        Files.writeString(file, json);
        var result = WWaypointsImporter.read(file, "minecraft:overworld");
        assertEquals(1, result.waypoints().size());
        var waypoint = result.waypoints().getFirst();
        assertEquals(-674.0, waypoint.x());
        assertEquals(78.0, waypoint.y());
        assertEquals(-266.0, waypoint.z());
        assertEquals("Base", waypoint.name());
        assertEquals("minecraft:overworld", waypoint.dimension());
    }
}
