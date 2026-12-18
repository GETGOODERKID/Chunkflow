package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowConfig;
import dev.chunkflow.ChunkFlowStats;
import dev.chunkflow.ChunkFlowUploadController;
import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Queue;

/**
 * Paces already-compiled chunk mesh uploads on the render thread.
 */
@Mixin(ChunkBuilder.class)
public abstract class ChunkUploadThrottleMixin {
    @Shadow
    @Final
    private Queue<Runnable> uploadQueue;

    @Inject(method = "upload", at = @At("HEAD"), cancellable = true)
    private void chunkflow$paceChunkUploads(CallbackInfo ci) {
        int pending = uploadQueue.size();
        ChunkFlowStats.pendingChunkUploads(pending);
        if (!ChunkFlowConfig.adaptiveChunkUploads || pending <= 1) return;

        int maxUploads = ChunkFlowUploadController.getUploadsPerFrame();
        long timeBudgetNanos = ChunkFlowUploadController.getUploadBudgetNanos();
        long start = System.nanoTime();
        int uploaded = 0;

        // Always make a little progress so a low-FPS spike cannot starve uploads.
        int minimumUploads = Math.min(pending, 1);
        while (uploaded < minimumUploads) {
            Runnable task = uploadQueue.poll();
            if (task == null) break;
            task.run();
            uploaded++;
        }

        while (uploaded < maxUploads && System.nanoTime() - start < timeBudgetNanos) {
            Runnable task = uploadQueue.poll();
            if (task == null) break;
            task.run();
            uploaded++;
        }

        ChunkFlowStats.chunkUploadBatch(uploaded, uploadQueue.size(), maxUploads);
        ci.cancel();
    }
}
