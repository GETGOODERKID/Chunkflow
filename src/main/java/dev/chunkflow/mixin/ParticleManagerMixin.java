package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowConfig;
import dev.chunkflow.ChunkFlowStats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void chunkflow$skipDistantParticles(ParticleEffect effect,
                                                  double x, double y, double z,
                                                  double velocityX, double velocityY, double velocityZ,
                                                  CallbackInfoReturnable<Particle> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!ChunkFlowConfig.particleDistanceCulling || client.player == null) return;
        double max = ChunkFlowConfig.particleMaxDistance;
        double dx = x - client.player.getX();
        double dy = y - client.player.getY();
        double dz = z - client.player.getZ();
        if (dx * dx + dy * dy + dz * dz > max * max) {
            ChunkFlowStats.particleCulled();
            cir.setReturnValue(null);
        }
    }
}
