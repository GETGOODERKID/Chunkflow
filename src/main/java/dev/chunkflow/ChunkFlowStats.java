package dev.chunkflow;

/** Live rolling counters used by the ChunkFlow F3 diagnostics. */
public final class ChunkFlowStats {
    private static final long WINDOW_NANOS = 1_000_000_000L;
    private static long windowStart = System.nanoTime();

    private static long distantEntities, occlusionTests, occludedEntities, distantBlockEntities, distantParticles;
    private static long leafFacesCulled;
    private static long uploadedChunkTasks, scheduledChunkCompiles;
    private static long compileTasksEnqueued, compileTasksReplaced, compileTasksRejected, compileTasksCancelled;
    private static int pendingChunkUploads, uploadBudget, pendingChunkCompiles, compileBudget, vanillaCompileQueue;
    private static double compileFrameMs = 16.7;

    private ChunkFlowStats() {}

    private static void rollWindow() {
        long now = System.nanoTime();
        if (now - windowStart >= WINDOW_NANOS) {
            distantEntities = occlusionTests = occludedEntities = distantBlockEntities = distantParticles = 0;
            leafFacesCulled = uploadedChunkTasks = scheduledChunkCompiles = 0;
            compileTasksEnqueued = compileTasksReplaced = compileTasksRejected = compileTasksCancelled = 0;
            windowStart = now;
        }
    }

    public static synchronized void entityDistanceCulled() { rollWindow(); distantEntities++; }
    public static synchronized void entityOcclusionTested() { rollWindow(); occlusionTests++; }
    public static synchronized void entityOcclusionCulled() { rollWindow(); occludedEntities++; }
    public static synchronized void blockEntityCulled() { rollWindow(); distantBlockEntities++; }
    public static synchronized void particleCulled() { rollWindow(); distantParticles++; }
    public static synchronized void leafFaceCulled() { rollWindow(); leafFacesCulled++; }

    public static synchronized void pendingChunkUploads(int pending) { pendingChunkUploads = pending; }
    public static synchronized void chunkUploadBatch(int uploaded, int pending, int budget) {
        rollWindow();
        uploadedChunkTasks += uploaded;
        pendingChunkUploads = pending;
        uploadBudget = budget;
    }

    public static synchronized void compileTaskEnqueued() { rollWindow(); compileTasksEnqueued++; }
    public static synchronized void compileTaskDispatched() { rollWindow(); scheduledChunkCompiles++; }
    public static synchronized void compileTaskReplaced() { rollWindow(); compileTasksReplaced++; }
    public static synchronized void compileTaskRejected() { rollWindow(); compileTasksRejected++; }
    public static synchronized void compileTaskCancelled() { rollWindow(); compileTasksCancelled++; }

    public static synchronized void chunkCompileBatch(int scheduled, int pending, int budget,
                                                       int vanillaQueued, double frameMs) {
        rollWindow();
        pendingChunkCompiles = pending;
        compileBudget = budget;
        vanillaCompileQueue = vanillaQueued;
        compileFrameMs = frameMs;
    }

    public static synchronized void pendingChunkCompiles(int pending) { pendingChunkCompiles = pending; }

    public static synchronized Snapshot snapshot() {
        rollWindow();
        return new Snapshot(distantEntities, occlusionTests, occludedEntities, distantBlockEntities,
                distantParticles, leafFacesCulled, uploadedChunkTasks, pendingChunkUploads, uploadBudget,
                scheduledChunkCompiles, pendingChunkCompiles, compileBudget, compileTasksEnqueued,
                compileTasksReplaced, compileTasksRejected, compileTasksCancelled, vanillaCompileQueue,
                compileFrameMs);
    }

    public record Snapshot(long distantEntities, long occlusionTests, long occludedEntities,
                           long distantBlockEntities, long distantParticles, long leafFacesCulled,
                           long uploadedChunkTasks, int pendingChunkUploads, int uploadBudget,
                           long scheduledChunkCompiles, int pendingChunkCompiles, int compileBudget,
                           long compileTasksEnqueued, long compileTasksReplaced, long compileTasksRejected,
                           long compileTasksCancelled, int vanillaCompileQueue, double compileFrameMs) {}
}
