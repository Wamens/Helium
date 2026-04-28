package dev.wamens.client;

import dev.wamens.config.HeliumConfig;
import dev.wamens.config.HeliumConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class HeliumRuntimeOptimizer {
    private static boolean originalStateCaptured;
    private static boolean optimizationsApplied;
    private static boolean originalEntityShadows;
    private static CloudRenderMode originalClouds;
    private static ParticlesMode originalParticles;
    private static double originalEntityDistanceScale;
    private static boolean originalChunkCulling;
    private static boolean originalVignette;
    private static boolean originalTransparency;
    private static boolean originalAmbientOcclusion;
    private static int originalWeatherRadius;
    private static int originalCloudRenderDistance;

    private HeliumRuntimeOptimizer() {
    }

    public static void onClientTick(MinecraftClient client) {
        if (client == null) {
            return;
        }

        if (client.getNetworkHandler() == null && !client.isIntegratedServerRunning()) {
            HeliumClientMetrics.reset();
            HeliumChunkOptimizer.clearState();
            HeliumRenderDiagnostics.reset();
            HeliumEngineOptimizer.reset();
        }

        captureOriginalState(client);
        HeliumRenderDiagnostics.update(client);
        HeliumEngineOptimizer.onClientTick(client);

        if (HeliumConfigManager.get().optimizations.enabled) {
            apply(client);
        } else if (optimizationsApplied) {
            restore(client);
        }
    }

    public static boolean shouldThrottleParticles(double x, double y, double z) {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.adaptiveParticles) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null) {
            return false;
        }

        int fps = client.getCurrentFps();

        if (fps >= config.particleLowFpsThreshold) {
            return false;
        }

        double distanceSquared = client.player.squaredDistanceTo(x, y, z);
        double nearParticleRange = 12.0D * 12.0D;

        if (distanceSquared <= nearParticleRange) {
            return false;
        }

        return client.world != null && client.world.random.nextDouble() < config.particleThrottleChance;
    }

    public static boolean shouldUseOptimizedParticleRendering() {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;
        return config.enabled && (config.particleFrustumCulling || config.particleDistanceCulling);
    }

    public static boolean shouldUseParticleFrustumCulling() {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;
        return config.enabled && config.particleFrustumCulling;
    }

    public static boolean shouldUseParticleDistanceCulling() {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;
        return config.enabled && config.particleDistanceCulling;
    }

    public static boolean shouldSkipParticleByDistance(double distanceSquared) {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.particleDistanceCulling) {
            return false;
        }

        double maxDistance = config.particleCullDistance;

        if (distanceSquared <= maxDistance * maxDistance) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        int fps = Math.max(1, client.getCurrentFps());

        if (fps > config.renderStressFpsThreshold) {
            return false;
        }

        double chance = fps <= config.renderPanicFpsThreshold ? 0.75D : 0.4D;
        return client.world != null && client.world.random.nextDouble() < chance;
    }

    public static boolean shouldCullBlockEntity(BlockPos blockPos, Vec3d cameraPos) {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.blockEntityCulling || blockPos == null || cameraPos == null) {
            return false;
        }

        double maxDistance = config.blockEntityRenderDistance;
        double distanceSquared = blockPos.getSquaredDistance(cameraPos);
        return distanceSquared > maxDistance * maxDistance;
    }

    public static boolean shouldCullEntity(Entity entity) {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.aggressiveEntityCulling) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Entity cameraEntity = client.getCameraEntity();

        if (cameraEntity == null || entity == null || entity == cameraEntity) {
            return false;
        }

        double maxDistance = config.entityCullDistance;
        return cameraEntity.squaredDistanceTo(entity) > maxDistance * maxDistance;
    }

    public static boolean shouldSkipRandomDisplayTicks() {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;
        return config.enabled && config.disableRandomDisplayTicks;
    }

    public static boolean shouldOptimizeRandomDisplayTicks() {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;
        return config.enabled && config.optimizeRandomDisplayTicks && !config.disableRandomDisplayTicks;
    }

    public static int getNearRandomDisplayTickIterations() {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;
        int fps = Math.max(1, MinecraftClient.getInstance().getCurrentFps());

        if (!config.enabled || !config.optimizeRandomDisplayTicks) {
            return 667;
        }

        if (fps <= config.renderPanicFpsThreshold) {
            return config.panicRandomDisplayTickIterations;
        }

        if (fps <= config.renderStressFpsThreshold) {
            return config.stressedRandomDisplayTickIterations;
        }

        return 667;
    }

    public static int getWideRandomDisplayTickIterations() {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;
        int fps = Math.max(1, MinecraftClient.getInstance().getCurrentFps());

        if (!config.enabled || !config.optimizeRandomDisplayTicks) {
            return 667;
        }

        if (fps <= config.renderPanicFpsThreshold) {
            return config.panicWideRandomDisplayTickIterations;
        }

        if (fps <= config.renderStressFpsThreshold) {
            return config.stressedWideRandomDisplayTickIterations;
        }

        return 667;
    }

    private static void captureOriginalState(MinecraftClient client) {
        if (originalStateCaptured) {
            return;
        }

        GameOptions options = client.options;
        originalEntityShadows = options.getEntityShadows().getValue();
        originalClouds = options.getCloudRenderMode().getValue();
        originalParticles = options.getParticles().getValue();
        originalEntityDistanceScale = options.getEntityDistanceScaling().getValue();
        originalChunkCulling = client.chunkCullingEnabled;
        originalVignette = options.getVignette().getValue();
        originalTransparency = options.getImprovedTransparency().getValue();
        originalAmbientOcclusion = options.getAo().getValue();
        originalWeatherRadius = options.getWeatherRadius().getValue();
        originalCloudRenderDistance = options.getCloudRenderDistance().getValue();
        originalStateCaptured = true;
    }

    private static void apply(MinecraftClient client) {
        GameOptions options = client.options;
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (config.disableEntityShadows) {
            options.getEntityShadows().setValue(false);
        }

        if (config.disableClouds) {
            options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        }

        if (config.forceDecreasedParticles) {
            options.getParticles().setValue(ParticlesMode.DECREASED);
        }

        if (config.lowerEntityDistance) {
            options.getEntityDistanceScaling().setValue(config.entityDistanceScale);
        }

        if (config.adaptiveRenderScaling) {
            applyAdaptiveRenderScaling(client, options, config);
        }

        if (config.forceChunkCulling) {
            client.chunkCullingEnabled = true;
        }

        if (config.disableVignette) {
            options.getVignette().setValue(false);
        }

        if (config.disableTransparency) {
            options.getImprovedTransparency().setValue(false);
        }

        if (config.disableAmbientOcclusion) {
            options.getAo().setValue(false);
        }

        optimizationsApplied = true;
    }

    private static void restore(MinecraftClient client) {
        if (!originalStateCaptured) {
            return;
        }

        GameOptions options = client.options;
        options.getEntityShadows().setValue(originalEntityShadows);
        options.getCloudRenderMode().setValue(originalClouds);
        options.getParticles().setValue(originalParticles);
        options.getEntityDistanceScaling().setValue(originalEntityDistanceScale);
        client.chunkCullingEnabled = originalChunkCulling;
        options.getVignette().setValue(originalVignette);
        options.getImprovedTransparency().setValue(originalTransparency);
        options.getAo().setValue(originalAmbientOcclusion);
        options.getWeatherRadius().setValue(originalWeatherRadius);
        options.getCloudRenderDistance().setValue(originalCloudRenderDistance);
        optimizationsApplied = false;
    }

    private static void applyAdaptiveRenderScaling(MinecraftClient client, GameOptions options, HeliumConfig.Optimizations config) {
        int fps = Math.max(1, client.getCurrentFps());

        if (fps <= config.renderPanicFpsThreshold) {
            options.getWeatherRadius().setValue(config.panicWeatherRadius);
            options.getCloudRenderDistance().setValue(config.panicCloudRenderDistance);

            if (config.budgetEntityDistance) {
                options.getEntityDistanceScaling().setValue(Math.min(options.getEntityDistanceScaling().getValue(), config.panicEntityDistanceScale));
            }

            return;
        }

        if (fps <= config.renderStressFpsThreshold) {
            options.getWeatherRadius().setValue(config.stressedWeatherRadius);
            options.getCloudRenderDistance().setValue(config.stressedCloudRenderDistance);

            if (config.budgetEntityDistance) {
                options.getEntityDistanceScaling().setValue(Math.min(options.getEntityDistanceScaling().getValue(), config.stressedEntityDistanceScale));
            }

            return;
        }

        options.getWeatherRadius().setValue(originalWeatherRadius);
        options.getCloudRenderDistance().setValue(originalCloudRenderDistance);
    }
}
