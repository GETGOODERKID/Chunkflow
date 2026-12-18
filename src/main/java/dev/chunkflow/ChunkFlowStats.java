package dev.chunkflow;

/**
 * Short rolling-window counters for the live ChunkFlow F3 overlay.
 */
public final class ChunkFlowStats {
    private static final long WINDOW_NANOS = 1_000_000_000L;
    private static long windowStart = System.nanoTime();

    private static long distantEntities;
    private static long occlusionTests;
    private static long occludedEntities;
    private static long distantBlockEntities;
    private static long distantParticles;
    private static long chunkUploads;
    private static int pendingChunkUploads;
    private static int lastUploadBudget;

    private ChunkFlowStats() {
    }

    private static void rollWindow() {
        long now = System.nanoTime();
        if (now - windowStart >= WINDOW_NANOS) {
            distantEntities = 0;
            occlusionTests = 0;
            occludedEntities = 0;
            distantBlockEntities = 0;
            distantParticles = 0;
            chunkUploads = 0;
            windowStart = now;
        }
    }

    public static synchronized void entityDistanceCulled() {
        rollWindow();
        distantEntities++;
    }

    public static synchronized void entityOcclusionTested() {
        rollWindow();
        occlusionTests++;
    }

    public static synchronized void entityOcclusionCulled() {
        rollWindow();
        occludedEntities++;
    }

    public static synchronized void blockEntityCulled() {
        rollWindow();
        distantBlockEntities++;
    }

    public static synchronized void particleCulled() {
        rollWindow();
        distantParticles++;
    }

    public static synchronized void chunkUploadBatch(int uploaded, int pending, int budget) {
        rollWindow();
        chunkUploads += uploaded;
        pendingChunkUploads = pending;
        lastUploadBudget = budget;
    }

    public static synchronized void pendingChunkUploads(int pending) {
        pendingChunkUploads = pending;
    }

    public static synchronized Snapshot snapshot() {
        rollWindow();
        return new Snapshot(distantEntities, occlusionTests, occludedEntities,
                distantBlockEntities, distantParticles, chunkUploads,
                pendingChunkUploads, lastUploadBudget);
    }

    public record Snapshot(long distantEntities, long occlusionTests, long occludedEntities,
                           long distantBlockEntities, long distantParticles,
                           long chunkUploads, int pendingChunkUploads,
                           int lastUploadBudget) {
    }
}
