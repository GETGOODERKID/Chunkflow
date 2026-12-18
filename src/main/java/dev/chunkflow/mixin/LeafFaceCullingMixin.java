package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowConfig;
import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Removes internal faces only where two leaf-tagged blocks touch.
 * No block states, drops, collision, or world simulation are changed.
 */
@Mixin(BlockModelRenderer.class)
public abstract class LeafFaceCullingMixin {
    @Inject(
            method = "shouldDrawFace(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/block/BlockState;ZLnet/minecraft/util/math/Direction;Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void chunkflow$cullLeafToLeafFace(BlockRenderView world, BlockState state,
                                                      boolean cull, Direction side, BlockPos pos,
                                                      CallbackInfoReturnable<Boolean> cir) {
        if (!ChunkFlowConfig.leafFaceCulling || !cull || !state.isIn(BlockTags.LEAVES)) {
            return;
        }

        BlockState adjacent = world.getBlockState(pos.offset(side));
        if (adjacent.isIn(BlockTags.LEAVES)) {
            cir.setReturnValue(false);
        }
    }
}
