package dev.wamens.client;

import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.ParticleRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.Submittable;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class MixinHooks {
    private MixinHooks() {
    }

    public static Submittable renderParticleRenderer(ParticleRenderer<?> renderer, Frustum frustum, Camera camera, float tickDelta) {
        if (renderer instanceof HeliumParticleRendererAccess optimized && HeliumRuntimeOptimizer.shouldUseOptimizedParticleRendering()) {
            return optimized.helium$renderOptimized(frustum, camera, tickDelta);
        }

        return renderer.render(frustum, camera, tickDelta);
    }

    public static boolean shouldRenderParticle(BillboardParticle particle, Frustum frustum, Camera camera) {
        Box box = particle.getBoundingBox();

        if (box == null) {
            return true;
        }

        if (HeliumRuntimeOptimizer.shouldUseParticleFrustumCulling() && !frustum.isVisible(box)) {
            return false;
        }

        Vec3d particlePos = box.getCenter();

        if (!frustum.intersectPoint(particlePos.x, particlePos.y, particlePos.z)) {
            return false;
        }

        if (!HeliumRuntimeOptimizer.shouldUseParticleDistanceCulling() || camera == null) {
            return true;
        }

        Vec3d cameraPos = camera.getCameraPos();

        if (cameraPos == null) {
            return true;
        }

        double distanceSquared = cameraPos.squaredDistanceTo(particlePos);
        return !HeliumRuntimeOptimizer.shouldSkipParticleByDistance(distanceSquared);
    }
}
