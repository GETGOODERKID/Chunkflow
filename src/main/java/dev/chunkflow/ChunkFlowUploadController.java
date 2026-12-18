package dev.chunkflow;

import net.minecraft.client.MinecraftClient;

/**
 * Small adaptive upload budget for the render-thread chunk upload queue.
 *
 * The budget is intentionally count-based: it bounds the amount of upload
 * work performed in one frame without changing how individual upload tasks run.
 */
public final class ChunkFlowUploadController {
    private static double smoothedFps = 60.0;

    private ChunkFlowUploadController() {
    }

    public static int getUploadsPerFrame() {
        MinecraftClient client = MinecraftClient.getInstance();
        int fps = client == null ? 60 : client.getCurrentFps();
        if (fps > 0) {
            smoothedFps = smoothedFps * 0.85 + fps * 0.15;
        }

        if (smoothedFps < 35.0) return 2;
        if (smoothedFps < 50.0) return 3;
        if (smoothedFps < 70.0) return 4;
        if (smoothedFps < 100.0) return 6;
        return 8;
    }

    public static double getSmoothedFps() {
        return smoothedFps;
    }
}
