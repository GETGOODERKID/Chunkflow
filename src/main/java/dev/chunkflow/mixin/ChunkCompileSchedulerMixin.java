package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowCompileQueue;
import dev.chunkflow.ChunkFlowConfig;
import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkBuilder.class)
public abstract class ChunkCompileSchedulerMixin {
    @Inject(method = "send(Lnet/minecraft/client/render/chunk/ChunkBuilder$BuiltChunk$Task;)V",
            at = @At("HEAD"), cancellable = true)
    private void chunkflow$queueChunkCompile(ChunkBuilder.BuiltChunk.Task task, CallbackInfo ci) {
        if (ChunkFlowCompileQueue.isReplaying() || !ChunkFlowConfig.adaptiveChunkCompilation) return;
        if (!net.minecraft.client.MinecraftClient.getInstance().isInSingleplayer()) return;
        if (ChunkFlowCompileQueue.enqueue((ChunkBuilder) (Object) this, task)) {
            ci.cancel();
        }
    }

    @Inject(method = "setWorld(Lnet/minecraft/client/world/ClientWorld;)V", at = @At("HEAD"))
    private void chunkflow$clearQueuedTasks(net.minecraft.client.world.ClientWorld world, CallbackInfo ci) {
        ChunkFlowCompileQueue.clearFor((ChunkBuilder) (Object) this);
    }
}
