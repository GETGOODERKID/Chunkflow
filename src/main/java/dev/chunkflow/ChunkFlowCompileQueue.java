package dev.chunkflow;

import dev.chunkflow.mixin.ChunkTaskAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.util.math.BlockPos;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Defers renderer task submission, then releases the nearest and prioritized
 * sections under a frame-time-aware budget. World and chunk simulation are untouched.
 */
public final class ChunkFlowCompileQueue {
    private static final int MAX_QUEUE_SIZE = 1536;
    private static final int MAX_ATTEMPTS_PER_TICK = 64;
    private static final ThreadLocal<Boolean> REPLAYING = ThreadLocal.withInitial(() -> false);
    private static final PriorityQueue<Entry> QUEUE = new PriorityQueue<>(
            Comparator.<Entry>comparingInt(entry -> entry.task.isPrioritized() ? 0 : 1)
                    .thenComparingDouble(entry -> entry.distanceSq)
                    .thenComparingLong(entry -> entry.sequence));
    private static final Map<Key, Entry> BY_SECTION = new HashMap<>();
    private static long sequence;
    private static volatile ChunkBuilder lastBuilder;

    private ChunkFlowCompileQueue() {}

    public static boolean isReplaying() {
        return REPLAYING.get();
    }

    public static synchronized boolean enqueue(ChunkBuilder builder, ChunkBuilder.BuiltChunk.Task task) {
        lastBuilder = builder;
        BlockPos origin = task.getOrigin();
        Key key = new Key(origin.asLong(), task.getClass());
        Entry previous = BY_SECTION.remove(key);
        if (previous != null) {
            QUEUE.remove(previous);
            previous.cancelled = true;
            previous.task.cancel();
            ChunkFlowStats.compileTaskReplaced();
        }
        if (QUEUE.size() >= MAX_QUEUE_SIZE) {
            ChunkFlowStats.compileTaskRejected();
            ChunkFlowStats.pendingChunkCompiles(QUEUE.size());
            return false;
        }

        double distanceSq = ChunkFlowCompileController.distanceSquared(
                origin.getX(), origin.getY(), origin.getZ());
        Entry entry = new Entry(builder, task, distanceSq, sequence++, key);
        QUEUE.add(entry);
        BY_SECTION.put(key, entry);
        ChunkFlowStats.compileTaskEnqueued();
        ChunkFlowStats.pendingChunkCompiles(QUEUE.size());
        return true;
    }

    public static void drain(MinecraftClient client) {
        if (!ChunkFlowConfig.adaptiveChunkCompilation
                || !ChunkFlowCompileController.isActive()
                || !client.isInSingleplayer()
                || client.world == null) {
            flush();
            return;
        }

        int scheduled = 0;
        int attempts = 0;
        ChunkBuilder observedBuilder = lastBuilder;
        int vanillaQueued = observedBuilder == null ? 0 : observedBuilder.getScheduledTaskCount();
        while (attempts < MAX_ATTEMPTS_PER_TICK && scheduled < ChunkFlowCompileController.getBudgetPerTick()) {
            Entry entry = poll();
            if (entry == null) break;
            attempts++;

            if (entry.cancelled || ((ChunkTaskAccessor) entry.task).chunkflow$getCancelled().get()) {
                ChunkFlowStats.compileTaskCancelled();
                continue;
            }

            int builderQueue = entry.builder.getScheduledTaskCount();
            vanillaQueued = Math.max(vanillaQueued, builderQueue);
            if (!ChunkFlowCompileController.canDispatch(builderQueue)) {
                requeue(entry);
                break;
            }

            dispatch(entry);
            ChunkFlowCompileController.onDispatched();
            scheduled++;
        }

        ChunkFlowStats.chunkCompileBatch(
                scheduled, size(), ChunkFlowCompileController.getBudgetPerTick(),
                vanillaQueued, ChunkFlowCompileController.getAverageFrameMs());
    }

    private static void flush() {
        int scheduled = 0;
        while (true) {
            Entry entry = poll();
            if (entry == null) break;
            if (entry.cancelled || ((ChunkTaskAccessor) entry.task).chunkflow$getCancelled().get()) {
                ChunkFlowStats.compileTaskCancelled();
                continue;
            }
            dispatch(entry);
            scheduled++;
        }
        ChunkFlowStats.chunkCompileBatch(scheduled, 0, 0, 0,
                ChunkFlowCompileController.getAverageFrameMs());
    }

    private static Entry poll() {
        synchronized (ChunkFlowCompileQueue.class) {
            while (!QUEUE.isEmpty()) {
                Entry entry = QUEUE.poll();
                if (entry.cancelled) continue;
                BY_SECTION.remove(entry.key, entry);
                ChunkFlowStats.pendingChunkCompiles(QUEUE.size());
                return entry;
            }
            ChunkFlowStats.pendingChunkCompiles(0);
            return null;
        }
    }

    private static synchronized void requeue(Entry entry) {
        if (entry.cancelled) return;
        Entry newer = BY_SECTION.get(entry.key);
        if (newer != null && newer != entry) {
            entry.cancelled = true;
            entry.task.cancel();
            ChunkFlowStats.compileTaskReplaced();
            return;
        }
        QUEUE.add(entry);
        BY_SECTION.put(entry.key, entry);
        ChunkFlowStats.pendingChunkCompiles(QUEUE.size());
    }

    private static void dispatch(Entry entry) {
        REPLAYING.set(true);
        try {
            entry.builder.send(entry.task);
            ChunkFlowStats.compileTaskDispatched();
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
