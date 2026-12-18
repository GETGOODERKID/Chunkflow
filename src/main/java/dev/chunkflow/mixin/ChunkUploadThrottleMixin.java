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
 * Spreads chunk mesh uploads across frames when the client is under load.
 * Individual upload Runnables are still executed unchanged on the render thread.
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
        if (!ChunkFlowConfig.adaptiveChunkUploads || pending <= 1) {
            return;
        }

        int budget = ChunkFlowUploadController.getUploadsPerFrame();
        int uploaded = 0;
        while (uploaded < budget) {
            Runnable task = uploadQueue.poll();
            if (task == null) {
                break;
            }
            task.run();
            uploaded++;
        }

        ChunkFlowStats.chunkUploadBatch(uploaded, uploadQueue.size(), budget);
        ci.cancel();
    }
}
