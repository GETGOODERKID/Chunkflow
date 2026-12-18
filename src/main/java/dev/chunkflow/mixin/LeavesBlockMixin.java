package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowConfig;
import dev.chunkflow.ChunkFlowStats;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Smart Leaves-style face culling: do not render a leaf face when the same
 * leaf block directly occupies the neighboring block position.
 * This changes block mesh visibility only, never block or world behavior.
 */
@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin {
    @Inject(
            method = "isSideInvisible(Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Direction;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void chunkflow$cullLeafAgainstLeaf(BlockState state, BlockState neighborState,
                                               Direction direction,
                                               CallbackInfoReturnable<Boolean> cir) {
        if (ChunkFlowConfig.leafFaceCulling
                && neighborState.getBlock() == state.getBlock()) {
            ChunkFlowStats.leafFaceCulled();
            cir.setReturnValue(true);
        }
    }
}
