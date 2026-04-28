package dev.wamens.mixin.client;

import dev.wamens.client.HeliumChunkOptimizer;
import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkBuilder.class)
public abstract class ChunkTaskPriorityMixin {
    @Inject(method = "send", at = @At("HEAD"), cancellable = true)
    private void helium$prioritizeChunkTasks(ChunkBuilder.BuiltChunk.Task task, CallbackInfo ci) {
        if (HeliumChunkOptimizer.shouldDropChunkTask((ChunkBuilder) (Object) this, task)) {
            task.cancel();
            ci.cancel();
        }
    }
}
