package dev.chunkflow;

import dev.chunkflow.mixin.ChunkTaskAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Defers chunk render tasks briefly, then submits important and nearby sections first.
 * This schedules rendering work only; it never changes chunk loading or world state.
 */
public final class ChunkFlowCompileQueue {
    private static final int MAX_QUEUE_SIZE = 1536;
    private static final ThreadLocal<Boolean> REPLAYING = ThreadLocal.withInitial(() -> false);
    private static final PriorityQueue<Entry> QUEUE = new PriorityQueue<>(
            Comparator.<Entry>comparingInt(entry -> entry.task.isPrioritized() ? 0 : 1)
                    .thenComparingDouble(entry -> entry.distanceSq)
                    .thenComparingLong(entry -> entry.sequence));
    private static final Map<Key, Entry> BY_SECTION = new HashMap<>();
    private static long sequence;
    private static int lastBudget;

    private ChunkFlowCompileQueue() {}

    public static boolean isReplaying() {
        return REPLAYING.get();
    }

    public static synchronized boolean enqueue(ChunkBuilder builder, ChunkBuilder.BuiltChunk.Task task) {
        BlockPos origin = task.getOrigin();
        long sectionKey = origin.asLong();
        Key key = new Key(sectionKey, task.getClass());
        Entry previous = BY_SECTION.remove(key);
        if (previous != null) {
            QUEUE.remove(previous);
            previous.cancelled = true;
            previous.task.cancel();
        }
        if (QUEUE.size() >= MAX_QUEUE_SIZE) return false;

        double distanceSq = distanceSquared(origin);
        Entry entry = new Entry(builder, task, distanceSq, sequence++, key);
        QUEUE.add(entry);
        BY_SECTION.put(key, entry);
        ChunkFlowStats.pendingChunkCompiles(QUEUE.size());
        return true;
    }

    public static void drain(MinecraftClient client) {
        if (!ChunkFlowConfig.adaptiveChunkCompilation) {
            flush(client);
            return;
        }
        if (!client.isInSingleplayer() || client.world == null) {
            flush(client);
            return;
        }

        int fps = client.getCurrentFps();
        int budget = fps <= 0 || fps < 30 ? 2 : fps < 45 ? 4 : fps < 60 ? 6 : fps < 90 ? 8 : 12;
        long timeBudgetNs = fps <= 0 || fps < 30 ? 300_000L : fps < 45 ? 450_000L : 650_000L;
        lastBudget = budget;
        long start = System.nanoTime();
        int scheduled = 0;
        int attempts = 0;

        while (scheduled < budget && attempts < budget * 3 && System.nanoTime() - start < timeBudgetNs) {
            Entry entry = poll();
            if (entry == null) break;
            attempts++;
            if (entry.cancelled || ((ChunkTaskAccessor) entry.task).chunkflow$getCancelled().get()) continue;
            dispatch(entry);
            scheduled++;
        }

        synchronized (ChunkFlowCompileQueue.class) {
            ChunkFlowStats.chunkCompileBatch(scheduled, QUEUE.size(), budget);
        }
    }

    private static void flush(MinecraftClient client) {
        int scheduled = 0;
        while (true) {
            Entry entry = poll();
            if (entry == null) break;
            if (entry.cancelled || ((ChunkTaskAccessor) entry.task).chunkflow$getCancelled().get()) continue;
            dispatch(entry);
            scheduled++;
        }
        ChunkFlowStats.chunkCompileBatch(scheduled, 0, 0);
    }

    private static Entry poll() {
        synchronized (ChunkFlowCompileQueue.class) {
            while (!QUEUE.isEmpty()) {
                Entry entry = QUEUE.poll();
                if (entry.cancelled) continue;
                BY_SECTION.remove(entry.key, entry);
                return entry;
            }
            ChunkFlowStats.pendingChunkCompiles(0);
            return null;
        }
    }

    private static void dispatch(Entry entry) {
        REPLAYING.set(true);
        try {
            entry.builder.send(entry.task);
        } finally {
            REPLAYING.set(false);
        }
    }

    public static synchronized void clearFor(ChunkBuilder builder) {
        QUEUE.removeIf(entry -> {
            if (entry.builder != builder) return false;
            entry.cancelled = true;
            BY_SECTION.remove(entry.key, entry);
            entry.task.cancel();
            return true;
        });
        ChunkFlowStats.pendingChunkCompiles(QUEUE.size());
    }

    public static synchronized int size() {
        return QUEUE.size();
    }

    public static int getLastBudget() {
        return lastBudget;
    }

    private static double distanceSquared(BlockPos origin) {
        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d camera = client.gameRenderer.getCamera().getCameraPos();
        double dx = origin.getX() + 8.0 - camera.x;
        double dy = origin.getY() + 8.0 - camera.y;
        double dz = origin.getZ() + 8.0 - camera.z;
        return dx * dx + dy * dy + dz * dz;
    }

    private record Key(long section, Class<?> taskType) {}

    private static final class Entry {
        private final ChunkBuilder builder;
        private final ChunkBuilder.BuiltChunk.Task task;
        private final double distanceSq;
        private final long sequence;
        private final Key key;
        private boolean cancelled;

        private Entry(ChunkBuilder builder, ChunkBuilder.BuiltChunk.Task task,
                      double distanceSq, long sequence, Key key) {
            this.builder = builder;
            this.task = task;
            this.distanceSq = distanceSq;
            this.sequence = sequence;
            this.key = key;
        }
    }
}
