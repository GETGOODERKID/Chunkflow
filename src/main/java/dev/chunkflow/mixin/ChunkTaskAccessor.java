package dev.chunkflow.mixin;

import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.atomic.AtomicBoolean;

@Mixin(ChunkBuilder.BuiltChunk.Task.class)
public interface ChunkTaskAccessor {
    @Accessor("cancelled")
    AtomicBoolean chunkflow$getCancelled();
}
