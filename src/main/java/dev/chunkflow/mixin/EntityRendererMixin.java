package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowConfig;
import dev.chunkflow.ChunkFlowStats;
import dev.chunkflow.EntityOcclusionCulling;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void chunkflow$cullDistantEntities(Entity entity, Frustum frustum,
                                                double x, double y, double z,
                                                CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (ChunkFlowConfig.entityDistanceCulling && client.player != null) {
            double max = ChunkFlowConfig.entityMaxDistance;
            double dx = entity.getX() - client.player.getX();
            double dy = entity.getY() - client.player.getY();
            double dz = entity.getZ() - client.player.getZ();
            if (dx * dx + dy * dy + dz * dz > max * max) {
                ChunkFlowStats.entityDistanceCulled();
                cir.setReturnValue(false);
                return;
            }
        }
        if (!EntityOcclusionCulling.shouldRender(entity)) {
            ChunkFlowStats.entityOcclusionCulled();
            cir.setReturnValue(false);
        }
    }
}
