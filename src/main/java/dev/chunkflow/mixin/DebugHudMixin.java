package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowClient;
import dev.chunkflow.ChunkFlowConfig;
import dev.chunkflow.ChunkFlowStats;
import dev.chunkflow.ChunkFlowUploadController;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.DebugHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DebugHud.class)
public abstract class DebugHudMixin {
    @Inject(method = "drawText(Lnet/minecraft/client/gui/DrawContext;Ljava/util/List;Z)V", at = @At("HEAD"))
    private void chunkflow$addDebugInfo(DrawContext context, List<String> lines, boolean left, CallbackInfo ci) {
        if (!left) return;

        String version = FabricLoader.getInstance()
                .getModContainer(ChunkFlowClient.MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        ChunkFlowStats.Snapshot stats = ChunkFlowStats.snapshot();

        lines.add(0, "§cChunkFlow alpha " + version);
        lines.add(1, "§7Entity distance: §f" + (ChunkFlowConfig.entityDistanceCulling ? stats.distantEntities() + " culled/s" : "OFF"));
        lines.add(2, occlusionLine(stats));
        lines.add(3, "§7Block entities: §f" + (ChunkFlowConfig.blockEntityDistanceCulling ? stats.distantBlockEntities() + " culled/s" : "OFF")
                + " §8| §7Particles: §f" + (ChunkFlowConfig.particleDistanceCulling ? stats.distantParticles() + " skipped/s" : "OFF"));
        lines.add(4, leafLine(stats));
        lines.add(5, compileLine(stats));
        lines.add(6, uploadLine(stats));
    }

    private static String occlusionLine(ChunkFlowStats.Snapshot stats) {
        if (!ChunkFlowConfig.entityOcclusionCulling) return "§7Entity occlusion: §fOFF";
        return "§7Entity occlusion: §f" + stats.occlusionTests() + " checks/s §8| §f" + stats.occludedEntities() + " hidden/s";
    }

    private static String leafLine(ChunkFlowStats.Snapshot stats) {
        if (!ChunkFlowConfig.leafFaceCulling) return "§7Leaf face culling: §fOFF";
        return "§7Leaf face culling: §aON §8| §f" + stats.leafFacesCulled() + " faces/s";
    }

    private static String compileLine(ChunkFlowStats.Snapshot stats) {
        if (!ChunkFlowConfig.adaptiveChunkCompilation) return "§7Chunk compilation: §fOFF";
        return "§7Chunk compile: §f" + stats.scheduledChunkCompiles() + "/s §8| §7Queued: §f"
                + stats.pendingChunkCompiles() + " §8| §7Budget: §f" + stats.compileBudget() + "/tick";
    }

    private static String uploadLine(ChunkFlowStats.Snapshot stats) {
        if (!ChunkFlowConfig.adaptiveChunkUploads) return "§7Chunk upload pacing: §fOFF";
        return "§7Chunk uploads: §f" + stats.uploadedChunkTasks() + "/s §8| §7Queued: §f"
                + stats.pendingChunkUploads() + " §8| §7Budget: §f" + ChunkFlowUploadController.getUploadsPerFrame() + "/frame";
    }
}
