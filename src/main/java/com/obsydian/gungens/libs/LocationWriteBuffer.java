// LocationWriteBuffer.java
package com.obsydian.gungens.libs;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import static java.nio.file.StandardOpenOption.*;

public class LocationWriteBuffer {
    private final Plugin plugin;
    private final ConcurrentLinkedQueue<Record> queue = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean flushing = new AtomicBoolean(false);
    private final Path root;

    // tune these
    private final int flushBatch = 256;      // flush when >= 256 records
    private final long flushMillis = 3000L;  // or every 3s

    public LocationWriteBuffer(Plugin plugin) throws IOException {
        this.plugin = plugin;
        this.root = plugin.getDataFolder().toPath().resolve("placements");
        Files.createDirectories(root);

        // periodic async flush
        plugin.getServer().getScheduler().runTaskTimerAsynchronously(
            plugin,
            this::flushIfNeededTimer,
            20L, // start after 1s
            60L  // every 3s (20t = 1s)
        );
    }

    public void enqueue(UUID playerId, Location loc, Block block) {
        // capture primitives fast on main thread
        queue.add(new Record(
            playerId,
            loc.getWorld().getUID(),
            loc.getX(), loc.getY(), loc.getZ(),
            loc.getYaw(), loc.getPitch(),
            (short) block.getType().getId(), // or block.getType().name() if you prefer strings
            System.currentTimeMillis()
        ));
        if (queue.size() >= flushBatch) {
            flushAsync();
        }
    }

    public void flushSync() {
        // Called in onDisable()
        drainToFiles();
    }

    private void flushIfNeededTimer() {
        if (!queue.isEmpty()) drainToFiles();
    }

    private void flushAsync() {
        if (!flushing.compareAndSet(false, true)) return;
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                drainToFiles();
            } finally {
                flushing.set(false);
            }
        });
    }

    private void drainToFiles() {
        Record r;
        // group-by player file; simple approach: append per record
        while ((r = queue.poll()) != null) {
            Path file = root.resolve(r.playerId + ".dat");
            try {
                writeRecord(file, r);
            } catch (IOException e) {
                plugin.getLogger().warning("Failed writing record for " + r.playerId + ": " + e.getMessage());
            }
        }
    }

    // binary framing: [len(int)] [payload bytes]
    private void writeRecord(Path file, Record r) throws IOException {
        // Serialize a single fixed-size payload (no Strings except UUIDs)
        // layout: 16B playerUUID + 16B worldUUID + 8*3 xyz + 4*2 yaw/pitch + 2B typeId + 8B ts
        ByteBuffer buf = ByteBuffer.allocate(4 + 16 + 16 + 8*3 + 4*2 + 2 + 8);
        int payloadSize = buf.capacity() - 4;
        buf.putInt(payloadSize);
        putUUID(buf, r.playerId);
        putUUID(buf, r.worldId);
        buf.putDouble(r.x).putDouble(r.y).putDouble(r.z);
        buf.putFloat(r.yaw).putFloat(r.pitch);
        buf.putShort(r.blockTypeId);
        buf.putLong(r.ts);
        buf.flip();

        try (FileChannel ch = FileChannel.open(file,
                CREATE, WRITE, APPEND, DSYNC)) {
            ch.write(buf);
        }
    }

    private static void putUUID(ByteBuffer b, UUID id) {
        b.putLong(id.getMostSignificantBits());
        b.putLong(id.getLeastSignificantBits());
    }

    private record Record(
        UUID playerId,
        UUID worldId,
        double x, double y, double z,
        float yaw, float pitch,
        short blockTypeId,
        long ts
    ) {}
}
