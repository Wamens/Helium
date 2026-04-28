package dev.wamens.mixin.client;

import dev.wamens.client.HeliumParticleRendererAccess;
import dev.wamens.client.MixinHooks;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.BillboardParticleRenderer;
import net.minecraft.client.particle.BillboardParticleSubmittable;
import net.minecraft.client.particle.ParticleRenderer;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.Submittable;
import net.minecraft.util.crash.CrashCallable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Objects;
import java.util.Queue;

@Mixin(BillboardParticleRenderer.class)
public abstract class BillboardParticleRendererMixin extends ParticleRenderer<BillboardParticle> implements HeliumParticleRendererAccess {
    @Shadow @Final private BillboardParticleSubmittable submittable;
    @Shadow @Final private ParticleTextureSheet textureSheet;

    protected BillboardParticleRendererMixin(net.minecraft.client.particle.ParticleManager particleManager) {
        super(particleManager);
    }

    @Override
    public Submittable helium$renderOptimized(Frustum frustum, Camera camera, float tickDelta) {
        Queue<BillboardParticle> queue = this.particles;

        for (BillboardParticle particle : queue) {
            if (!MixinHooks.shouldRenderParticle(particle, frustum, camera)) {
                continue;
            }

            try {
                particle.render(this.submittable, camera, tickDelta);
            } catch (Throwable throwable) {
                CrashReport report = CrashReport.create(throwable, "Rendering Particle");
                CrashReportSection section = report.addElement("Particle being rendered");
                section.add("Particle", (CrashCallable<String>) Objects.requireNonNull(particle)::toString);
                section.add("Particle Type", (CrashCallable<String>) Objects.requireNonNull(this.textureSheet)::name);
                throw new CrashException(report);
            }
        }

        return this.submittable;
    }
}
