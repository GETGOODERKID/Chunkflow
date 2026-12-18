package dev.chunkflow;

import net.minecraft.client.MinecraftClient;

/**
 * Frame-rate-aware pacing for already-compiled chunk mesh uploads.
 * This controller is independent of chunk compilation and never changes
 * render distance, chunk loading, or world simulation.
 */
public final class ChunkFlowUploadController {
    private static double averageFrameMs = 16.7;
    private static int spikeTicks;

    private ChunkFlowUploadController() {}

    public static void beginTick(MinecraftClient client) {
        int fps = client.getCurrentFps();
        if (fps <= 0) return;

        double frameMs = 1000.0 / fps;
        averageFrameMs = averageFrameMs * 0.85 + frameMs * 0.15;

        if (frameMs >= 18.0) {
            spikeTicks = 4;
        } else if (spikeTicks > 0) {
            spikeTicks--;
        }
    }

    public static int getUploadsPerFrame() {
        if (averageFrameMs >= 22.0) return 1;
        if (averageFrameMs >= 16.7) return 2;
        if (averageFrameMs >= 11.5) return 4;
        return 8;
    }

    public static long getUploadBudgetNanos() {
        if (spikeTicks > 0 || averageFrameMs >= 22.0) return 0L;
        if (averageFrameMs >= 16.7) return 300_000L;
        if (averageFrameMs >= 11.5) return 700_000L;
        return 1_500_000L;
    }

    public static double getAverageFrameMs() {
        return averageFrameMs;
    }
}
