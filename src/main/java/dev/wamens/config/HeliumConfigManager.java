package dev.wamens.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.wamens.Helium;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class HeliumConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("helium.json");

    private static HeliumConfig config = new HeliumConfig();

    private HeliumConfigManager() {
    }

    public static HeliumConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                HeliumConfig loaded = GSON.fromJson(reader, HeliumConfig.class);
                if (loaded != null) {
                    config = loaded;
                }
            } catch (Exception exception) {
                Helium.LOGGER.error("Failed to read Helium config, using defaults", exception);
                config = new HeliumConfig();
            }
        } else {
            config = new HeliumConfig();
            save();
        }

        sanitize();
        return config;
    }

    public static void save() {
        sanitize();

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (Exception exception) {
            Helium.LOGGER.error("Failed to save Helium config", exception);
        }
    }

    public static HeliumConfig get() {
        return config;
    }

    private static void sanitize() {
        if (config == null) {
            config = new HeliumConfig();
        }

        if (config.hud == null) {
            config.hud = new HeliumConfig.Hud();
        }

        if (config.experience == null) {
            config.experience = new HeliumConfig.Experience();
        }

        if (config.optimizations == null) {
            config.optimizations = new HeliumConfig.Optimizations();
        }

        if (config.hud.mode == null) {
            config.hud.mode = HeliumConfig.HudMode.EXPANDED;
        }

        if (config.optimizations.profile == null) {
            config.optimizations.profile = HeliumConfig.Profile.BALANCED;
        }

        config.hud.x = clamp(config.hud.x, 0, 2000);
        config.hud.y = clamp(config.hud.y, 0, 2000);
        config.optimizations.particleLowFpsThreshold = clamp(config.optimizations.particleLowFpsThreshold, 15, 300);
        config.optimizations.particleThrottleChance = clamp(config.optimizations.particleThrottleChance, 0.0D, 1.0D);
        config.optimizations.particleCullDistance = clamp(config.optimizations.particleCullDistance, 16.0D, 256.0D);
        config.optimizations.blockEntityRenderDistance = clamp(config.optimizations.blockEntityRenderDistance, 16.0D, 256.0D);
        config.optimizations.entityDistanceScale = clamp(config.optimizations.entityDistanceScale, 0.25D, 1.0D);
        config.optimizations.entityCullDistance = clamp(config.optimizations.entityCullDistance, 16.0D, 256.0D);
        config.optimizations.stressedRandomDisplayTickIterations = clamp(config.optimizations.stressedRandomDisplayTickIterations, 32, 667);
        config.optimizations.panicRandomDisplayTickIterations = clamp(config.optimizations.panicRandomDisplayTickIterations, 16, config.optimizations.stressedRandomDisplayTickIterations);
        config.optimizations.stressedWideRandomDisplayTickIterations = clamp(config.optimizations.stressedWideRandomDisplayTickIterations, 0, 667);
        config.optimizations.panicWideRandomDisplayTickIterations = clamp(config.optimizations.panicWideRandomDisplayTickIterations, 0, config.optimizations.stressedWideRandomDisplayTickIterations);
        config.optimizations.terrainUpdateIntervalMs = clamp(config.optimizations.terrainUpdateIntervalMs, 0, 500);
        config.optimizations.chunkRebuildQueueThreshold = clamp(config.optimizations.chunkRebuildQueueThreshold, 1, 256);
        config.optimizations.chunkRebuildDistance = clamp(config.optimizations.chunkRebuildDistance, 16.0D, 256.0D);
        config.optimizations.chunkRebuildIntervalMs = clamp(config.optimizations.chunkRebuildIntervalMs, 0, 2000);
        config.optimizations.lightBurstWindowMs = clamp(config.optimizations.lightBurstWindowMs, 0, 1000);
        config.optimizations.renderStressFpsThreshold = clamp(config.optimizations.renderStressFpsThreshold, 20, 300);
        config.optimizations.renderPanicFpsThreshold = clamp(config.optimizations.renderPanicFpsThreshold, 15, config.optimizations.renderStressFpsThreshold);
        config.optimizations.stressedWeatherRadius = clamp(config.optimizations.stressedWeatherRadius, 0, 16);
        config.optimizations.panicWeatherRadius = clamp(config.optimizations.panicWeatherRadius, 0, 16);
        config.optimizations.stressedCloudRenderDistance = clamp(config.optimizations.stressedCloudRenderDistance, 0, 64);
        config.optimizations.panicCloudRenderDistance = clamp(config.optimizations.panicCloudRenderDistance, 0, 64);
        config.optimizations.stressedEntityDistanceScale = clamp(config.optimizations.stressedEntityDistanceScale, 0.25D, 1.0D);
        config.optimizations.panicEntityDistanceScale = clamp(config.optimizations.panicEntityDistanceScale, 0.25D, config.optimizations.stressedEntityDistanceScale);
        config.optimizations.chunkScheduleIntervalMs = clamp(config.optimizations.chunkScheduleIntervalMs, 0, 1000);
        config.optimizations.entityTickStressFpsThreshold = clamp(config.optimizations.entityTickStressFpsThreshold, 20, 300);
        config.optimizations.entityTickPanicFpsThreshold = clamp(config.optimizations.entityTickPanicFpsThreshold, 15, config.optimizations.entityTickStressFpsThreshold);
        config.optimizations.entityTickBudgetDistance = clamp(config.optimizations.entityTickBudgetDistance, 16.0D, 256.0D);
        config.optimizations.blockEntityTickBudgetDistance = clamp(config.optimizations.blockEntityTickBudgetDistance, 16.0D, 256.0D);
        config.optimizations.eventBudgetDistance = clamp(config.optimizations.eventBudgetDistance, 16.0D, 256.0D);
        config.optimizations.chunkTaskQueueBudget = clamp(config.optimizations.chunkTaskQueueBudget, 1, 256);
        config.optimizations.prioritizedChunkTaskDistance = clamp(config.optimizations.prioritizedChunkTaskDistance, 16.0D, 256.0D);
        config.optimizations.lowPriorityChunkTaskDistance = clamp(config.optimizations.lowPriorityChunkTaskDistance, config.optimizations.prioritizedChunkTaskDistance, 256.0D);
        config.optimizations.lowPriorityChunkTaskIntervalMs = clamp(config.optimizations.lowPriorityChunkTaskIntervalMs, 0, 2000);
        config.optimizations.chunkUploadQueueBudget = clamp(config.optimizations.chunkUploadQueueBudget, 1, 64);
        config.optimizations.chunkBufferReserve = clamp(config.optimizations.chunkBufferReserve, 0, 8);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
