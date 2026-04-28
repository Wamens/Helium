package dev.wamens.mixin.client;

import dev.wamens.client.HeliumChunkOptimizer;
import net.minecraft.client.render.ChunkRenderingDataPreparer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkRenderingDataPreparer.class)
public abstract class ChunkRenderingDataPreparerMixin {
    @Inject(method = "scheduleTerrainUpdate", at = @At("HEAD"), cancellable = true)
    private void helium$throttleTerrainUpdates(CallbackInfo ci) {
        if (HeliumChunkOptimizer.shouldThrottleTerrainUpdate()) {
            ci.cancel();
        }
    }
}
