package dev.wamens.client;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.Submittable;

public interface HeliumParticleRendererAccess {
    Submittable helium$renderOptimized(Frustum frustum, Camera camera, float tickDelta);
}
