package dev.chunkflow.mixin;
import dev.chunkflow.ChunkFlowConfig;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BlockEntityRenderer.class)
public interface BlockEntityRendererMixin {
 @Inject(method="isInRenderDistance",at=@At("HEAD"),cancellable=true)
 private void chunkflow$capDistance(BlockEntity entity,Vec3d camera,CallbackInfoReturnable<Boolean> cir){
  if(!ChunkFlowConfig.blockEntityDistanceCulling)return;
  double vanilla=((BlockEntityRenderer<?,?>)(Object)this).getRenderDistance();
  double limit=Math.min(vanilla,ChunkFlowConfig.blockEntityMaxDistance);
  cir.setReturnValue(entity.getPos().toCenterPos().squaredDistanceTo(camera)<=limit*limit);
 }
}
