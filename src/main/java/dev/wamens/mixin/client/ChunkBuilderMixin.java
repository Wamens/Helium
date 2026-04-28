package dev.wamens.mixin.client;

import dev.wamens.client.HeliumChunkOptimizer;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.chunk.ChunkRendererRegionBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkBuilder.class)
public abstract class ChunkBuilderMixin {
    @Inject(method = "scheduleRunTasks", at = @At("HEAD"), cancellable = true)
    private void helium$applyChunkUploadBackpressure(CallbackInfo ci) {
        if (HeliumChunkOptimizer.shouldPauseTaskDispatch((ChunkBuilder) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "rebuild", at = @At("HEAD"), cancellable = true)
    private void helium$deferDistantChunkRebuilds(ChunkBuilder.BuiltChunk builtChunk, ChunkRendererRegionBuilder regionBuilder, CallbackInfo ci) {
        if (HeliumChunkOptimizer.shouldDeferChunkRebuild((ChunkBuilder) (Object) this, builtChunk)) {
            ci.cancel();
        }
    }
}
