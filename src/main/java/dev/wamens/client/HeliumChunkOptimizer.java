package dev.wamens.client;

import dev.wamens.config.HeliumConfig;
import dev.wamens.config.HeliumConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class HeliumChunkOptimizer {
    private static final long CHUNK_REBUILD_TTL_MS = 15_000L;
    private static final long CHUNK_SCHEDULE_TTL_MS = 10_000L;
    private static final long LOW_PRIORITY_TASK_TTL_MS = 15_000L;
    private static final Map<Long, Long> LAST_CHUNK_REBUILD = new ConcurrentHashMap<>();
    private static final Map<Long, Long> LAST_CHUNK_SCHEDULE = new ConcurrentHashMap<>();
    private static final Map<Long, Long> LAST_LOW_PRIORITY_TASK = new ConcurrentHashMap<>();

    private static volatile long lastTerrainUpdateAt;
    private static volatile long lastLightBurstAt;
    private static volatile long lastPruneAt;
    private static volatile long suppressedChunkSchedules;
    private static volatile long deferredChunkRebuilds;
    private static volatile long throttledTerrainUpdates;
    private static volatile long lightBurstEvents;
    private static volatile long droppedChunkTasks;
    private static volatile long admittedPriorityChunkTasks;
    private static volatile long pausedChunkTaskDispatches;

    private HeliumChunkOptimizer() {
    }

    public static void recordLightUpdateBurst() {
        lastLightBurstAt = System.currentTimeMillis();
        lightBurstEvents++;
    }

    public static boolean shouldThrottleTerrainUpdate() {
        pruneState();
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.throttleTerrainUpdates) {
            return false;
        }

        long now = System.currentTimeMillis();
        long interval = config.terrainUpdateIntervalMs;

        if (config.smoothLightBurstUpdates && now - lastLightBurstAt <= config.lightBurstWindowMs) {
            interval = Math.max(interval, config.terrainUpdateIntervalMs * 2L);
        }

        if (now - lastTerrainUpdateAt < interval) {
            throttledTerrainUpdates++;
            return true;
        }

        lastTerrainUpdateAt = now;
        return false;
    }

    public static boolean shouldDeferChunkRebuild(ChunkBuilder chunkBuilder, ChunkBuilder.BuiltChunk builtChunk) {
        pruneState();
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.deferChunkRebuilds || chunkBuilder == null || builtChunk == null) {
            return false;
        }

        if (chunkBuilder.getScheduledTaskCount() < config.chunkRebuildQueueThreshold) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d cameraPos = client.gameRenderer == null || client.getCameraEntity() == null
            ? null
            : new Vec3d(client.getCameraEntity().getX(), client.getCameraEntity().getY(), client.getCameraEntity().getZ());

        BlockPos origin = builtChunk.getOrigin();

        if (cameraPos == null || origin == null) {
            return false;
        }

        double maxDistance = config.chunkRebuildDistance;
        double distanceSquared = origin.getSquaredDistance(cameraPos);

        if (distanceSquared <= maxDistance * maxDistance) {
            return false;
        }

        long sectionPos = builtChunk.getSectionPos();
        long now = System.currentTimeMillis();
        long last = LAST_CHUNK_REBUILD.getOrDefault(sectionPos, 0L);

        if (now - last < config.chunkRebuildIntervalMs) {
            deferredChunkRebuilds++;
            return true;
        }

        LAST_CHUNK_REBUILD.put(sectionPos, now);
        return false;
    }

    public static boolean shouldSuppressChunkSchedule(int chunkX, int chunkY, int chunkZ) {
        pruneState();
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.dedupeChunkRenderScheduling) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d cameraPos = client.getCameraEntity() == null
            ? null
            : new Vec3d(client.getCameraEntity().getX(), client.getCameraEntity().getY(), client.getCameraEntity().getZ());

        if (cameraPos == null) {
            return false;
        }

        BlockPos chunkOrigin = new BlockPos(chunkX * 16, chunkY * 16, chunkZ * 16);
        double distanceSquared = chunkOrigin.getSquaredDistance(cameraPos);

        if (distanceSquared < 32.0D * 32.0D) {
            return false;
        }

        long key = (((long) chunkX & 0x3FFFFFL) << 42) | (((long) chunkY & 0xFFFFFL) << 22) | ((long) chunkZ & 0x3FFFFFL);
        long now = System.currentTimeMillis();
        long last = LAST_CHUNK_SCHEDULE.getOrDefault(key, 0L);

        if (now - last < config.chunkScheduleIntervalMs) {
            suppressedChunkSchedules++;
            return true;
        }

        LAST_CHUNK_SCHEDULE.put(key, now);
        return false;
    }

    public static boolean shouldDropChunkTask(ChunkBuilder chunkBuilder, ChunkBuilder.BuiltChunk.Task task) {
        pruneState();
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.prioritizeChunkTasks || chunkBuilder == null || task == null) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d cameraPos = client.getCameraEntity() == null
            ? null
            : new Vec3d(client.getCameraEntity().getX(), client.getCameraEntity().getY(), client.getCameraEntity().getZ());

        BlockPos origin = task.getOrigin();

        if (cameraPos == null || origin == null) {
            return false;
        }

        double distanceSquared = origin.getSquaredDistance(cameraPos);
        double prioritizedDistance = config.prioritizedChunkTaskDistance;

        if (task.isPrioritized() || distanceSquared <= prioritizedDistance * prioritizedDistance) {
            admittedPriorityChunkTasks++;
            return false;
        }

        if (chunkBuilder.getScheduledTaskCount() < config.chunkTaskQueueBudget) {
            return false;
        }

        double lowPriorityDistance = config.lowPriorityChunkTaskDistance;

        if (distanceSquared <= lowPriorityDistance * lowPriorityDistance) {
            return false;
        }

        long key = origin.asLong();
        long now = System.currentTimeMillis();
        long last = LAST_LOW_PRIORITY_TASK.getOrDefault(key, 0L);

        if (now - last < config.lowPriorityChunkTaskIntervalMs) {
            droppedChunkTasks++;
            return true;
        }

        LAST_LOW_PRIORITY_TASK.put(key, now);
        return false;
    }

    public static boolean shouldPauseTaskDispatch(ChunkBuilder chunkBuilder) {
        pruneState();
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.throttleChunkTaskDispatch || chunkBuilder == null) {
            return false;
        }

        if (chunkBuilder.getChunksToUpload() < config.chunkUploadQueueBudget) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        int fps = Math.max(1, client.getCurrentFps());

        if (fps > config.renderStressFpsThreshold && chunkBuilder.getFreeBufferCount() > config.chunkBufferReserve) {
            return false;
        }

        pausedChunkTaskDispatches++;
        return true;
    }

    public static long getSuppressedChunkSchedules() {
        return suppressedChunkSchedules;
    }

    public static long getDeferredChunkRebuilds() {
        return deferredChunkRebuilds;
    }

    public static long getThrottledTerrainUpdates() {
        return throttledTerrainUpdates;
    }

    public static long getLightBurstEvents() {
        return lightBurstEvents;
    }

    public static long getDroppedChunkTasks() {
        return droppedChunkTasks;
    }

    public static long getAdmittedPriorityChunkTasks() {
        return admittedPriorityChunkTasks;
    }

    public static long getPausedChunkTaskDispatches() {
        return pausedChunkTaskDispatches;
    }

    public static void clearState() {
        LAST_CHUNK_REBUILD.clear();
        LAST_CHUNK_SCHEDULE.clear();
        LAST_LOW_PRIORITY_TASK.clear();
        lastTerrainUpdateAt = 0L;
        lastLightBurstAt = 0L;
        lastPruneAt = 0L;
        suppressedChunkSchedules = 0L;
        deferredChunkRebuilds = 0L;
        throttledTerrainUpdates = 0L;
        lightBurstEvents = 0L;
        droppedChunkTasks = 0L;
        admittedPriorityChunkTasks = 0L;
        pausedChunkTaskDispatches = 0L;
    }

    private static void pruneState() {
        long now = System.currentTimeMillis();

        if (now - lastPruneAt < 5_000L) {
            return;
        }

        lastPruneAt = now;
        pruneOlderThan(LAST_CHUNK_REBUILD, now - CHUNK_REBUILD_TTL_MS);
        pruneOlderThan(LAST_CHUNK_SCHEDULE, now - CHUNK_SCHEDULE_TTL_MS);
        pruneOlderThan(LAST_LOW_PRIORITY_TASK, now - LOW_PRIORITY_TASK_TTL_MS);
    }

    private static void pruneOlderThan(Map<Long, Long> map, long cutoff) {
        map.entrySet().removeIf(entry -> entry.getValue() < cutoff);
    }
}
