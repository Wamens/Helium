package dev.wamens.client;

import dev.wamens.config.HeliumConfig;
import dev.wamens.config.HeliumConfigManager;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class HeliumEngineOptimizer {
    private static long clientTickCounter;
    private static volatile int entityTicksSkippedThisTick;
    private static volatile int blockEntityTicksSkippedThisTick;
    private static volatile int collisionQueriesSkippedThisTick;
    private static volatile int worldEventsSkippedThisTick;
    private static volatile long totalEntityTicksSkipped;
    private static volatile long totalBlockEntityTicksSkipped;
    private static volatile long totalCollisionQueriesSkipped;
    private static volatile long totalWorldEventsSkipped;

    private HeliumEngineOptimizer() {
    }

    public static void onClientTick(MinecraftClient client) {
        clientTickCounter++;
        entityTicksSkippedThisTick = 0;
        blockEntityTicksSkippedThisTick = 0;
        collisionQueriesSkippedThisTick = 0;
        worldEventsSkippedThisTick = 0;
    }

    public static boolean shouldSkipClientEntityTick(Entity entity) {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.budgetClientEntityTicks) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (entity == null || client.player == null || client.getCameraEntity() == null) {
            return false;
        }

        if (entity == client.player || entity == client.getCameraEntity() || entity instanceof PlayerEntity || entity instanceof ItemEntity) {
            return false;
        }

        int fps = Math.max(1, client.getCurrentFps());
        int interval = getBudgetInterval(fps, config.entityTickStressFpsThreshold, config.entityTickPanicFpsThreshold);

        if (interval <= 1) {
            return false;
        }

        double maxDistance = config.entityTickBudgetDistance;

        if (client.getCameraEntity().squaredDistanceTo(entity) <= maxDistance * maxDistance) {
            return false;
        }

        boolean skip = Math.floorMod(entity.getId() + (int) clientTickCounter, interval) != 0;

        if (skip) {
            entityTicksSkippedThisTick++;
            totalEntityTicksSkipped++;
        }

        return skip;
    }

    public static boolean shouldSkipClientBlockEntityTick(BlockPos pos, BlockEntity blockEntity) {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.budgetClientBlockEntityTicks) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (pos == null || client.player == null || client.getCameraEntity() == null) {
            return false;
        }

        int fps = Math.max(1, client.getCurrentFps());
        int interval = getBudgetInterval(fps, config.entityTickStressFpsThreshold, config.entityTickPanicFpsThreshold);

        if (interval <= 1) {
            return false;
        }

        double maxDistance = config.blockEntityTickBudgetDistance;

        if (pos.getSquaredDistance(client.getCameraEntity().getX(), client.getCameraEntity().getY(), client.getCameraEntity().getZ()) <= maxDistance * maxDistance) {
            return false;
        }

        boolean skip = Math.floorMod(pos.hashCode() + (int) clientTickCounter, interval) != 0;

        if (skip) {
            blockEntityTicksSkippedThisTick++;
            totalBlockEntityTicksSkipped++;
        }

        return skip;
    }

    public static boolean shouldSkipCrammingQuery(Entity entity, Box box) {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.budgetClientCollisionQueries) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getCameraEntity() == null || box == null || entity instanceof PlayerEntity) {
            return false;
        }

        int fps = Math.max(1, client.getCurrentFps());

        if (fps > config.entityTickStressFpsThreshold) {
            return false;
        }

        Vec3d center = box.getCenter();
        double maxDistance = config.eventBudgetDistance;

        if (client.getCameraEntity().squaredDistanceTo(center) <= maxDistance * maxDistance) {
            return false;
        }

        collisionQueriesSkippedThisTick++;
        totalCollisionQueriesSkipped++;
        return true;
    }

    public static boolean shouldSkipWorldEvent(BlockPos pos, boolean globalEvent) {
        HeliumConfig.Optimizations config = HeliumConfigManager.get().optimizations;

        if (!config.enabled || !config.budgetClientWorldEvents || globalEvent) {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getCameraEntity() == null || pos == null) {
            return false;
        }

        int fps = Math.max(1, client.getCurrentFps());

        if (fps > config.entityTickStressFpsThreshold) {
            return false;
        }

        double maxDistance = config.eventBudgetDistance;

        if (pos.getSquaredDistance(client.getCameraEntity().getX(), client.getCameraEntity().getY(), client.getCameraEntity().getZ()) <= maxDistance * maxDistance) {
            return false;
        }

        worldEventsSkippedThisTick++;
        totalWorldEventsSkipped++;
        return true;
    }

    public static int getEntityTicksSkippedThisTick() {
        return entityTicksSkippedThisTick;
    }

    public static int getBlockEntityTicksSkippedThisTick() {
        return blockEntityTicksSkippedThisTick;
    }

    public static long getTotalEntityTicksSkipped() {
        return totalEntityTicksSkipped;
    }

    public static long getTotalBlockEntityTicksSkipped() {
        return totalBlockEntityTicksSkipped;
    }

    public static int getCollisionQueriesSkippedThisTick() {
        return collisionQueriesSkippedThisTick;
    }

    public static int getWorldEventsSkippedThisTick() {
        return worldEventsSkippedThisTick;
    }

    public static void reset() {
        clientTickCounter = 0L;
        entityTicksSkippedThisTick = 0;
        blockEntityTicksSkippedThisTick = 0;
        collisionQueriesSkippedThisTick = 0;
        worldEventsSkippedThisTick = 0;
        totalEntityTicksSkipped = 0L;
        totalBlockEntityTicksSkipped = 0L;
        totalCollisionQueriesSkipped = 0L;
        totalWorldEventsSkipped = 0L;
    }

    private static int getBudgetInterval(int fps, int stressThreshold, int panicThreshold) {
        if (fps <= panicThreshold) {
            return 4;
        }

        if (fps <= stressThreshold) {
            return 2;
        }

        return 1;
    }
}
