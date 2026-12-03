package dev.yevqo.trapkit.data;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** Small Litematica NBT codec for block-only regions; entity/tile-entity payloads are intentionally omitted. */
public final class LitematicCodec {
    private static final int MAX_BLOCKS = 250_000;
    private LitematicCodec() {}

    public static BlueprintModel read(Path path) throws IOException {
        Map<String, Object> root;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(
                new GZIPInputStream(Files.newInputStream(path))))) {
            int type = in.readUnsignedByte();
            if (type != 10) throw new IOException("Not an NBT compound");
            in.readUTF();
            root = (Map<String, Object>) readPayload(in, 10);
        } catch (RuntimeException exception) {
            throw new IOException("Invalid Litematica NBT: " + exception.getMessage(), exception);
        }

        Object regionsValue = root.get("Regions");
        if (!(regionsValue instanceof Map<?, ?> regions)) throw new IOException("Litematica file has no Regions");
        record LocatedBlock(int x, int y, int z, String state) {}
        List<LocatedBlock> located = new ArrayList<>();
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;

        for (Map.Entry<?, ?> regionEntry : regions.entrySet()) {
            if (!(regionEntry.getValue() instanceof Map<?, ?> region)) continue;
            Map<?, ?> size = map(region.get("Size"));
            Map<?, ?> position = map(region.get("Position"));
            int rawX = number(size.get("x")).intValue();
            int rawY = number(size.get("y")).intValue();
            int rawZ = number(size.get("z")).intValue();
            int sx = Math.abs(rawX), sy = Math.abs(rawY), sz = Math.abs(rawZ);
            if (sx == 0 || sy == 0 || sz == 0) continue;
            long volume = (long) sx * sy * sz;
            if (volume > 2_000_000L) throw new IOException("Litematica region exceeds safety limit");
            List<?> palette = list(region.get("BlockStatePalette"));
            long[] states = longs(region.get("BlockStates"));
            if (palette.isEmpty()) continue;
            int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(palette.size() - 1));
            int perLong = 64 / bits;
            long mask = (1L << bits) - 1L;
            int baseX = number(position.get("x")).intValue();
            int baseY = number(position.get("y")).intValue();
            int baseZ = number(position.get("z")).intValue();
            int limit = (int) Math.min(volume, MAX_BLOCKS - located.size());
            for (int index = 0; index < limit; index++) {
                int word = index / perLong;
                if (word >= states.length) break;
                int shift = (index % perLong) * bits;
                int paletteIndex = (int) ((states[word] >>> shift) & mask);
                if (paletteIndex < 0 || paletteIndex >= palette.size()) continue;
                String state = stateName(palette.get(paletteIndex));
                if (state.endsWith(":air") || state.equals("minecraft:air")
                        || state.endsWith(":cave_air") || state.endsWith(":void_air")) continue;
                int localX = index % sx;
                int localZ = (index / sx) % sz;
                int localY = index / (sx * sz);
                int x = baseX + (rawX < 0 ? -localX : localX);
                int y = baseY + (rawY < 0 ? -localY : localY);
                int z = baseZ + (rawZ < 0 ? -localZ : localZ);
                located.add(new LocatedBlock(x, y, z, state));
                minX = Math.min(minX, x); minY = Math.min(minY, y); minZ = Math.min(minZ, z);
                maxX = Math.max(maxX, x); maxY = Math.max(maxY, y); maxZ = Math.max(maxZ, z);
            }
            if (located.size() >= MAX_BLOCKS) break;
        }
        if (located.isEmpty()) throw new IOException("No supported blocks found in Litematica file");
        final int originX = minX, originY = minY, originZ = minZ;
        List<BlueprintModel.BlueprintBlock> blocks = located.stream()
                .map(b -> new BlueprintModel.BlueprintBlock(b.x() - originX, b.y() - originY,
                        b.z() - originZ, b.state())).toList();
        return new BlueprintModel(path.getFileName().toString(), maxX - originX + 1,
                maxY - originY + 1, maxZ - originZ + 1, blocks);
    }

    public static void write(Path path, BlueprintModel model) throws IOException {
        if (model.blocks().size() > MAX_BLOCKS) throw new IOException("Blueprint exceeds export safety limit");
        Map<String, Integer> paletteIndex = new LinkedHashMap<>();
        paletteIndex.put("minecraft:air", 0);
        for (var block : model.blocks()) paletteIndex.putIfAbsent(block.state(), paletteIndex.size());
        List<String> palette = new ArrayList<>(paletteIndex.keySet());
        int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(palette.size() - 1));
        int perLong = 64 / bits;
        int volume = Math.multiplyExact(Math.multiplyExact(model.sizeX(), model.sizeY()), model.sizeZ());
        long[] packed = new long[(volume + perLong - 1) / perLong];
        for (var block : model.blocks()) {
            if (block.x() < 0 || block.x() >= model.sizeX() || block.y() < 0 || block.y() >= model.sizeY()
                    || block.z() < 0 || block.z() >= model.sizeZ()) continue;
            int index = block.x() + block.z() * model.sizeX()
                    + block.y() * model.sizeX() * model.sizeZ();
            int word = index / perLong;
            int shift = (index % perLong) * bits;
            packed[word] |= ((long) paletteIndex.get(block.state())) << shift;
        }

        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(
                new GZIPOutputStream(Files.newOutputStream(path))))) {
            out.writeByte(10); out.writeUTF("");
            writeInt(out, "Version", 6);
            writeInt(out, "MinecraftDataVersion", currentDataVersion());
            writeCompoundStart(out, "Metadata");
            writeString(out, "Name", model.name());
            writeString(out, "Author", "TrapKit");
            writeString(out, "Description", "Exported by TrapKit");
            writeLong(out, "TimeCreated", System.currentTimeMillis());
            writeLong(out, "TimeModified", System.currentTimeMillis());
            writeLong(out, "TotalVolume", volume);
            writeLong(out, "TotalBlocks", model.blocks().size());
            writeInt(out, "RegionCount", 1);
            writeCompoundStart(out, "EnclosingSize");
            writeInt(out, "x", model.sizeX()); writeInt(out, "y", model.sizeY()); writeInt(out, "z", model.sizeZ());
            writeCompoundEnd(out);
            writeCompoundEnd(out);
            writeCompoundStart(out, "Regions");
            writeCompoundStart(out, "TrapKit");
            writeCompoundStart(out, "Position");
            writeInt(out, "x", 0); writeInt(out, "y", 0); writeInt(out, "z", 0);
            writeCompoundEnd(out);
            writeCompoundStart(out, "Size");
            writeInt(out, "x", model.sizeX()); writeInt(out, "y", model.sizeY()); writeInt(out, "z", model.sizeZ());
            writeCompoundEnd(out);
            out.writeByte(9); out.writeUTF("BlockStatePalette"); out.writeByte(10); out.writeInt(palette.size());
            for (String state : palette) {
                int propertyStart = state.indexOf('[');
                String blockName = propertyStart < 0 ? state : state.substring(0, propertyStart);
                writeString(out, "Name", blockName);
                if (propertyStart >= 0 && state.endsWith("]")) {
                    String propertyText = state.substring(propertyStart + 1, state.length() - 1);
                    if (!propertyText.isBlank()) {
                        writeCompoundStart(out, "Properties");
                        for (String property : propertyText.split(",")) {
                            int separator = property.indexOf('=');
                            if (separator > 0) writeString(out, property.substring(0, separator).trim(),
                                    property.substring(separator + 1).trim());
                        }
                        writeCompoundEnd(out);
                    }
                }
                writeCompoundEnd(out);
            }
            out.writeByte(12); out.writeUTF("BlockStates"); out.writeInt(packed.length);
            for (long value : packed) out.writeLong(value);
            writeEmptyList(out, "TileEntities", 10);
            writeEmptyList(out, "Entities", 10);
            writeEmptyList(out, "PendingBlockTicks", 10);
            writeEmptyList(out, "PendingFluidTicks", 10);
            writeCompoundEnd(out);
            writeCompoundEnd(out);
            out.writeByte(0);
        }
    }

    private static Object readPayload(DataInputStream in, int type) throws IOException {
        return switch (type) {
            case 1 -> in.readByte();
            case 2 -> in.readShort();
            case 3 -> in.readInt();
            case 4 -> in.readLong();
            case 5 -> in.readFloat();
            case 6 -> in.readDouble();
            case 7 -> { int n = checkedLength(in.readInt()); byte[] a = new byte[n]; in.readFully(a); yield a; }
            case 8 -> in.readUTF();
            case 9 -> {
                int child = in.readUnsignedByte(); int n = checkedLength(in.readInt());
                List<Object> list = new ArrayList<>(Math.min(n, 100000));
                for (int i = 0; i < n; i++) list.add(readPayload(in, child));
                yield list;
            }
            case 10 -> {
                Map<String, Object> map = new HashMap<>();
                while (true) {
                    int child = in.readUnsignedByte();
                    if (child == 0) break;
                    String name = in.readUTF();
                    map.put(name, readPayload(in, child));
                }
                yield map;
            }
            case 11 -> { int n = checkedLength(in.readInt()); int[] a = new int[n]; for (int i=0;i<n;i++) a[i]=in.readInt(); yield a; }
            case 12 -> { int n = checkedLength(in.readInt()); long[] a = new long[n]; for (int i=0;i<n;i++) a[i]=in.readLong(); yield a; }
            default -> throw new IOException("Unsupported NBT tag " + type);
        };
    }

    private static int checkedLength(int n) throws IOException {
        if (n < 0 || n > 10_000_000) throw new IOException("NBT array/list exceeds safety limit");
        return n;
    }
    private static Map<?, ?> map(Object o) { return o instanceof Map<?, ?> m ? m : Map.of(); }
    private static List<?> list(Object o) { return o instanceof List<?> l ? l : List.of(); }
    private static Number number(Object o) { return o instanceof Number n ? n : 0; }
    private static long[] longs(Object o) { return o instanceof long[] a ? a : new long[0]; }
    private static String stateName(Object o) {
        Map<?, ?> state = map(o);
        Object name = state.get("Name");
        if (!(name instanceof String blockName)) return "minecraft:air";
        Map<?, ?> properties = map(state.get("Properties"));
        if (properties.isEmpty()) return blockName;
        List<String> entries = new ArrayList<>();
        properties.entrySet().stream()
                .sorted(java.util.Comparator.comparing(entry -> String.valueOf(entry.getKey())))
                .forEach(entry -> entries.add(entry.getKey() + "=" + entry.getValue()));
        return blockName + "[" + String.join(",", entries) + "]";
    }

    private static int currentDataVersion() {
        try {
            return net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version();
        } catch (IllegalStateException exception) {
            // Unit tests may run without Minecraft bootstrap; zero keeps the NBT payload readable.
            return 0;
        }
    }

    private static void writeInt(DataOutputStream o, String n, int v) throws IOException { o.writeByte(3); o.writeUTF(n); o.writeInt(v); }
    private static void writeLong(DataOutputStream o, String n, long v) throws IOException { o.writeByte(4); o.writeUTF(n); o.writeLong(v); }
    private static void writeString(DataOutputStream o, String n, String v) throws IOException { o.writeByte(8); o.writeUTF(n); o.writeUTF(v); }
    private static void writeCompoundStart(DataOutputStream o, String n) throws IOException { o.writeByte(10); o.writeUTF(n); }
    private static void writeCompoundEnd(DataOutputStream o) throws IOException { o.writeByte(0); }
    private static void writeEmptyList(DataOutputStream o, String n, int type) throws IOException { o.writeByte(9); o.writeUTF(n); o.writeByte(type); o.writeInt(0); }
}
