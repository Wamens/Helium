package dev.wamens.mixin.client;

import dev.wamens.client.MixinHooks;
import dev.wamens.client.HeliumRuntimeOptimizer;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.ParticleRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.Submittable;
import net.minecraft.client.render.SubmittableBatch;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(
        method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void helium$throttleParticles(ParticleEffect parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> cir) {
        if (HeliumRuntimeOptimizer.shouldThrottleParticles(x, y, z)) {
            cir.setReturnValue(null);
        }
    }

    @Redirect(
        method = "addToBatch",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/particle/ParticleRenderer;render(Lnet/minecraft/client/render/Frustum;Lnet/minecraft/client/render/Camera;F)Lnet/minecraft/client/render/Submittable;"
        )
    )
    private Submittable helium$renderParticlesThroughHooks(ParticleRenderer<?> renderer, Frustum frustum, Camera camera, float tickDelta) {
        return MixinHooks.renderParticleRenderer(renderer, frustum, camera, tickDelta);
    }
}
