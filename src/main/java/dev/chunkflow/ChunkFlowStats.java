package dev.chunkflow;

/** Live rolling counters used by the ChunkFlow F3 diagnostics. */
public final class ChunkFlowStats {
    private static final long WINDOW_NANOS = 1_000_000_000L;
    private static long windowStart = System.nanoTime();

    private static long distantEntities;
    private static long occlusionTests;
    private static long occludedEntities;
    private static long distantBlockEntities;
    private static long distantParticles;
    private static long leafFacesCulled;
    private static long uploadedChunkTasks;
    private static int pendingChunkUploads;
    private static int uploadBudget;

    private ChunkFlowStats() {}

    private static void rollWindow() {
        long now = System.nanoTime();
        if (now - windowStart >= WINDOW_NANOS) {
            distantEntities = 0;
            occlusionTests = 0;
            occludedEntities = 0;
            distantBlockEntities = 0;
            distantParticles = 0;
            leafFacesCulled = 0;
            uploadedChunkTasks = 0;
            windowStart = now;
        }
    }

    public static synchronized void entityDistanceCulled() { rollWindow(); distantEntities++; }
    public static synchronized void entityOcclusionTested() { rollWindow(); occlusionTests++; }
    public static synchronized void entityOcclusionCulled() { rollWindow(); occludedEntities++; }
    public static synchronized void blockEntityCulled() { rollWindow(); distantBlockEntities++; }
    public static synchronized void particleCulled() { rollWindow(); distantParticles++; }
    public static synchronized void leafFaceCulled() { rollWindow(); leafFacesCulled++; }

    public static synchronized void pendingChunkUploads(int pending) {
        pendingChunkUploads = pending;
    }

    public static synchronized void chunkUploadBatch(int uploaded, int pending, int budget) {
        rollWindow();
        uploadedChunkTasks += uploaded;
        pendingChunkUploads = pending;
        uploadBudget = budget;
    }

    public static synchronized Snapshot snapshot() {
        rollWindow();
        return new Snapshot(distantEntities, occlusionTests, occludedEntities,
                distantBlockEntities, distantParticles, leafFacesCulled,
                uploadedChunkTasks, pendingChunkUploads, uploadBudget);
    }

    public record Snapshot(long distantEntities, long occlusionTests, long occludedEntities,
                           long distantBlockEntities, long distantParticles, long leafFacesCulled,
                           long uploadedChunkTasks, int pendingChunkUploads, int uploadBudget) {}
}
