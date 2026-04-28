package dev.wamens.config;

public final class HeliumConfig {
    public Hud hud = new Hud();
    public Optimizations optimizations = new Optimizations();
    public Experience experience = new Experience();

    public enum Profile {
        BALANCED,
        EXTREME,
        CUSTOM
    }

    public enum HudMode {
        COMPACT,
        EXPANDED
    }

    public static final class Hud {
        public boolean enabled = true;
        public HudMode mode = HudMode.EXPANDED;
        public boolean showFps = true;
        public boolean showTps = true;
        public boolean showMspt = true;
        public boolean showServerIp = true;
        public boolean showOptimizationState = true;
        public boolean showRendererDiagnostics = true;
        public boolean background = true;
        public int x = 8;
        public int y = 8;

        public Hud copy() {
            Hud copy = new Hud();
            copy.enabled = this.enabled;
            copy.mode = this.mode;
            copy.showFps = this.showFps;
            copy.showTps = this.showTps;
            copy.showMspt = this.showMspt;
            copy.showServerIp = this.showServerIp;
            copy.showOptimizationState = this.showOptimizationState;
            copy.showRendererDiagnostics = this.showRendererDiagnostics;
            copy.background = this.background;
            copy.x = this.x;
            copy.y = this.y;
            return copy;
        }
    }

    public static final class Experience {
        public boolean showStartupSplash = true;
        public boolean firstRun = true;
        public boolean onboardingCompleted = false;
        public boolean benchmarkHints = true;

        public Experience copy() {
            Experience copy = new Experience();
            copy.showStartupSplash = this.showStartupSplash;
            copy.firstRun = this.firstRun;
            copy.onboardingCompleted = this.onboardingCompleted;
            copy.benchmarkHints = this.benchmarkHints;
            return copy;
        }
    }

    public static final class Optimizations {
        public Profile profile = Profile.BALANCED;
        public boolean enabled = true;
        public boolean adaptiveParticles = true;
        public int particleLowFpsThreshold = 110;
        public double particleThrottleChance = 0.55D;
        public boolean particleFrustumCulling = true;
        public boolean particleDistanceCulling = true;
        public double particleCullDistance = 96.0D;
        public boolean blockEntityCulling = true;
        public double blockEntityRenderDistance = 72.0D;
        public boolean forceChunkCulling = true;
        public boolean disableEntityShadows = true;
        public boolean disableClouds = true;
        public boolean lowerEntityDistance = true;
        public double entityDistanceScale = 0.85D;
        public boolean forceDecreasedParticles = true;
        public boolean disableVignette = false;
        public boolean disableTransparency = false;
        public boolean disableAmbientOcclusion = false;
        public boolean aggressiveEntityCulling = false;
        public double entityCullDistance = 96.0D;
        public boolean disableRandomDisplayTicks = false;
        public boolean optimizeRandomDisplayTicks = true;
        public int stressedRandomDisplayTickIterations = 512;
        public int panicRandomDisplayTickIterations = 288;
        public int stressedWideRandomDisplayTickIterations = 288;
        public int panicWideRandomDisplayTickIterations = 96;
        public boolean throttleTerrainUpdates = true;
        public int terrainUpdateIntervalMs = 35;
        public boolean deferChunkRebuilds = true;
        public int chunkRebuildQueueThreshold = 18;
        public double chunkRebuildDistance = 96.0D;
        public int chunkRebuildIntervalMs = 250;
        public boolean smoothLightBurstUpdates = true;
        public int lightBurstWindowMs = 150;
        public boolean adaptiveRenderScaling = true;
        public int renderStressFpsThreshold = 100;
        public int renderPanicFpsThreshold = 70;
        public int stressedWeatherRadius = 4;
        public int panicWeatherRadius = 0;
        public int stressedCloudRenderDistance = 8;
        public int panicCloudRenderDistance = 4;
        public boolean budgetEntityDistance = true;
        public double stressedEntityDistanceScale = 0.75D;
        public double panicEntityDistanceScale = 0.5D;
        public boolean dedupeChunkRenderScheduling = true;
        public int chunkScheduleIntervalMs = 125;
        public boolean budgetClientEntityTicks = true;
        public int entityTickStressFpsThreshold = 95;
        public int entityTickPanicFpsThreshold = 70;
        public double entityTickBudgetDistance = 48.0D;
        public boolean budgetClientBlockEntityTicks = true;
        public double blockEntityTickBudgetDistance = 48.0D;
        public boolean budgetClientCollisionQueries = true;
        public boolean budgetClientWorldEvents = true;
        public double eventBudgetDistance = 64.0D;
        public boolean prioritizeChunkTasks = true;
        public int chunkTaskQueueBudget = 24;
        public double prioritizedChunkTaskDistance = 48.0D;
        public double lowPriorityChunkTaskDistance = 96.0D;
        public int lowPriorityChunkTaskIntervalMs = 300;
        public boolean throttleChunkTaskDispatch = true;
        public int chunkUploadQueueBudget = 14;
        public int chunkBufferReserve = 1;

        public Optimizations copy() {
            Optimizations copy = new Optimizations();
            copy.profile = this.profile;
            copy.enabled = this.enabled;
            copy.adaptiveParticles = this.adaptiveParticles;
            copy.particleLowFpsThreshold = this.particleLowFpsThreshold;
            copy.particleThrottleChance = this.particleThrottleChance;
            copy.particleFrustumCulling = this.particleFrustumCulling;
            copy.particleDistanceCulling = this.particleDistanceCulling;
            copy.particleCullDistance = this.particleCullDistance;
            copy.blockEntityCulling = this.blockEntityCulling;
            copy.blockEntityRenderDistance = this.blockEntityRenderDistance;
            copy.forceChunkCulling = this.forceChunkCulling;
            copy.disableEntityShadows = this.disableEntityShadows;
            copy.disableClouds = this.disableClouds;
            copy.lowerEntityDistance = this.lowerEntityDistance;
            copy.entityDistanceScale = this.entityDistanceScale;
            copy.forceDecreasedParticles = this.forceDecreasedParticles;
            copy.disableVignette = this.disableVignette;
            copy.disableTransparency = this.disableTransparency;
            copy.disableAmbientOcclusion = this.disableAmbientOcclusion;
            copy.aggressiveEntityCulling = this.aggressiveEntityCulling;
            copy.entityCullDistance = this.entityCullDistance;
            copy.disableRandomDisplayTicks = this.disableRandomDisplayTicks;
            copy.optimizeRandomDisplayTicks = this.optimizeRandomDisplayTicks;
            copy.stressedRandomDisplayTickIterations = this.stressedRandomDisplayTickIterations;
            copy.panicRandomDisplayTickIterations = this.panicRandomDisplayTickIterations;
            copy.stressedWideRandomDisplayTickIterations = this.stressedWideRandomDisplayTickIterations;
            copy.panicWideRandomDisplayTickIterations = this.panicWideRandomDisplayTickIterations;
            copy.throttleTerrainUpdates = this.throttleTerrainUpdates;
            copy.terrainUpdateIntervalMs = this.terrainUpdateIntervalMs;
            copy.deferChunkRebuilds = this.deferChunkRebuilds;
            copy.chunkRebuildQueueThreshold = this.chunkRebuildQueueThreshold;
            copy.chunkRebuildDistance = this.chunkRebuildDistance;
            copy.chunkRebuildIntervalMs = this.chunkRebuildIntervalMs;
            copy.smoothLightBurstUpdates = this.smoothLightBurstUpdates;
            copy.lightBurstWindowMs = this.lightBurstWindowMs;
            copy.adaptiveRenderScaling = this.adaptiveRenderScaling;
            copy.renderStressFpsThreshold = this.renderStressFpsThreshold;
            copy.renderPanicFpsThreshold = this.renderPanicFpsThreshold;
            copy.stressedWeatherRadius = this.stressedWeatherRadius;
            copy.panicWeatherRadius = this.panicWeatherRadius;
            copy.stressedCloudRenderDistance = this.stressedCloudRenderDistance;
            copy.panicCloudRenderDistance = this.panicCloudRenderDistance;
            copy.budgetEntityDistance = this.budgetEntityDistance;
            copy.stressedEntityDistanceScale = this.stressedEntityDistanceScale;
            copy.panicEntityDistanceScale = this.panicEntityDistanceScale;
            copy.dedupeChunkRenderScheduling = this.dedupeChunkRenderScheduling;
            copy.chunkScheduleIntervalMs = this.chunkScheduleIntervalMs;
            copy.budgetClientEntityTicks = this.budgetClientEntityTicks;
            copy.entityTickStressFpsThreshold = this.entityTickStressFpsThreshold;
            copy.entityTickPanicFpsThreshold = this.entityTickPanicFpsThreshold;
            copy.entityTickBudgetDistance = this.entityTickBudgetDistance;
            copy.budgetClientBlockEntityTicks = this.budgetClientBlockEntityTicks;
            copy.blockEntityTickBudgetDistance = this.blockEntityTickBudgetDistance;
            copy.budgetClientCollisionQueries = this.budgetClientCollisionQueries;
            copy.budgetClientWorldEvents = this.budgetClientWorldEvents;
            copy.eventBudgetDistance = this.eventBudgetDistance;
            copy.prioritizeChunkTasks = this.prioritizeChunkTasks;
            copy.chunkTaskQueueBudget = this.chunkTaskQueueBudget;
            copy.prioritizedChunkTaskDistance = this.prioritizedChunkTaskDistance;
            copy.lowPriorityChunkTaskDistance = this.lowPriorityChunkTaskDistance;
            copy.lowPriorityChunkTaskIntervalMs = this.lowPriorityChunkTaskIntervalMs;
            copy.throttleChunkTaskDispatch = this.throttleChunkTaskDispatch;
            copy.chunkUploadQueueBudget = this.chunkUploadQueueBudget;
            copy.chunkBufferReserve = this.chunkBufferReserve;
            return copy;
        }
    }

    public HeliumConfig copy() {
        HeliumConfig copy = new HeliumConfig();
        copy.hud = this.hud.copy();
        copy.optimizations = this.optimizations.copy();
        copy.experience = this.experience.copy();
        return copy;
    }

    public void copyFrom(HeliumConfig other) {
        this.hud = other.hud.copy();
        this.optimizations = other.optimizations.copy();
        this.experience = other.experience.copy();
    }
}
