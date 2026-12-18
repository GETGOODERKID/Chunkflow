package dev.chunkflow;

/**
 * Frame-time-aware pacing for already-compiled chunk mesh uploads.
 * Uploads remain on the render thread; this only spreads queued work across frames.
 */
public final class ChunkFlowUploadController {
    private ChunkFlowUploadController() {}

    public static int getUploadsPerFrame() {
        double frameMs = ChunkFlowCompileController.getAverageFrameMs();
        if (frameMs >= 22.0) return 1;
        if (frameMs >= 16.7) return 2;
        if (frameMs >= 11.5) return 4;
        return 8;
    }

    public static long getUploadBudgetNanos() {
        if (ChunkFlowCompileController.isSpikeActive()) return 0L;
        double frameMs = ChunkFlowCompileController.getAverageFrameMs();
        if (frameMs >= 22.0) return 0L;
        if (frameMs >= 16.7) return 300_000L;
        if (frameMs >= 11.5) return 700_000L;
        return 1_500_000L;
    }
}
