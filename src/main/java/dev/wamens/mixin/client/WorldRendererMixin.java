package dev.wamens.mixin.client;

import dev.wamens.client.HeliumChunkOptimizer;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Inject(method = "scheduleChunkRender", at = @At("HEAD"), cancellable = true)
    private void helium$dedupeDistantChunkRenderSchedules(int chunkX, int chunkY, int chunkZ, CallbackInfo ci) {
        if (HeliumChunkOptimizer.shouldSuppressChunkSchedule(chunkX, chunkY, chunkZ)) {
            ci.cancel();
        }
    }
}
