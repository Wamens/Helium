package dev.wamens.mixin.client;

import dev.wamens.client.HeliumEngineOptimizer;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.chunk.WorldChunk$DirectBlockEntityTickInvoker")
public abstract class DirectBlockEntityTickInvokerMixin {
    @Shadow
    @Final
    WorldChunk worldChunk;

    @Shadow
    public abstract net.minecraft.util.math.BlockPos getPos();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void helium$budgetClientBlockEntityTicks(CallbackInfo ci) {
        if (!this.worldChunk.getWorld().isClient()) {
            return;
        }

        BlockEntity blockEntity = this.worldChunk.getBlockEntity(this.getPos());

        if (HeliumEngineOptimizer.shouldSkipClientBlockEntityTick(this.getPos(), blockEntity)) {
            ci.cancel();
        }
    }
}
