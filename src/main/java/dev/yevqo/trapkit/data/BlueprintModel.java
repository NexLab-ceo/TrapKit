package dev.yevqo.trapkit.data;

import java.util.List;

public record BlueprintModel(String name, int sizeX, int sizeY, int sizeZ, List<BlueprintBlock> blocks) {
    public BlueprintModel {
        name = name == null || name.isBlank() ? "Untitled blueprint" : name;
        sizeX = Math.max(1, sizeX);
        sizeY = Math.max(1, sizeY);
        sizeZ = Math.max(1, sizeZ);
        blocks = blocks == null ? List.of() : List.copyOf(blocks);
    }

    public record BlueprintBlock(int x, int y, int z, String state) {
        public BlueprintBlock {
            state = state == null || state.isBlank() ? "minecraft:stone" : state;
        }
    }
}
