package dev.wamens.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder;

import java.util.Locale;

public final class HeliumRenderDiagnostics {
    private static final int SAMPLE_COUNT = 120;
    private static final double[] FRAME_MS_SAMPLES = new double[SAMPLE_COUNT];
    private static int sampleIndex;
    private static int sampleSize;

    private static volatile State state = State.empty();

    private HeliumRenderDiagnostics() {
    }

    public static void update(MinecraftClient client) {
        int fps = Math.max(1, client.getCurrentFps());
        FRAME_MS_SAMPLES[sampleIndex] = 1000.0D / fps;
        sampleIndex = (sampleIndex + 1) % SAMPLE_COUNT;
        sampleSize = Math.min(sampleSize + 1, SAMPLE_COUNT);

        WorldRenderer worldRenderer = client.worldRenderer;
        ChunkBuilder chunkBuilder = worldRenderer == null ? null : worldRenderer.getChunkBuilder();
        int scheduledTasks = chunkBuilder == null ? 0 : chunkBuilder.getScheduledTaskCount();
        int uploads = chunkBuilder == null ? 0 : chunkBuilder.getChunksToUpload();
        int freeBuffers = chunkBuilder == null ? 0 : chunkBuilder.getFreeBufferCount();
        int completedChunks = worldRenderer == null ? 0 : worldRenderer.getCompletedChunkCount();

        double averageFrameMs = computeAverageFrameMs();
        String workload = classifyWorkload(fps, scheduledTasks, uploads, completedChunks);
        state = new State(averageFrameMs, workload, scheduledTasks, uploads, freeBuffers, completedChunks,
            HeliumChunkOptimizer.getSuppressedChunkSchedules(),
            HeliumChunkOptimizer.getDeferredChunkRebuilds(),
            HeliumChunkOptimizer.getThrottledTerrainUpdates(),
            HeliumChunkOptimizer.getLightBurstEvents(),
            HeliumChunkOptimizer.getDroppedChunkTasks(),
            HeliumChunkOptimizer.getAdmittedPriorityChunkTasks(),
            HeliumChunkOptimizer.getPausedChunkTaskDispatches());
    }

    public static State getState() {
        return state;
    }

    public static void reset() {
        sampleIndex = 0;
        sampleSize = 0;

        for (int index = 0; index < FRAME_MS_SAMPLES.length; index++) {
            FRAME_MS_SAMPLES[index] = 0.0D;
        }

        state = State.empty();
    }

    private static double computeAverageFrameMs() {
        if (sampleSize == 0) {
            return 0.0D;
        }

        double total = 0.0D;

        for (int index = 0; index < sampleSize; index++) {
            total += FRAME_MS_SAMPLES[index];
        }

        return total / sampleSize;
    }

    private static String classifyWorkload(int fps, int scheduledTasks, int uploads, int completedChunks) {
        if (scheduledTasks > 24 || uploads > 8) {
            return "Chunk-bound";
        }

        if (fps < 60) {
            return "Render-stressed";
        }

        if (completedChunks < 200) {
            return "Streaming";
        }

        return "Stable";
    }

    public record State(
        double averageFrameMs,
        String workload,
        int scheduledTasks,
        int uploads,
        int freeBuffers,
        int completedChunks,
        long suppressedChunkSchedules,
        long deferredChunkRebuilds,
        long throttledTerrainUpdates,
        long lightBurstEvents,
        long droppedChunkTasks,
        long admittedPriorityChunkTasks,
        long pausedChunkTaskDispatches
    ) {
        private static State empty() {
            return new State(0.0D, "Booting", 0, 0, 0, 0, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
        }

        public String frameMsString() {
            return String.format(Locale.US, "%.1f", averageFrameMs);
        }
    }
}
