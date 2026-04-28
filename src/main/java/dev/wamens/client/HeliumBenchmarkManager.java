package dev.wamens.client;

import dev.wamens.config.HeliumConfig;
import dev.wamens.config.HeliumConfigManager;
import dev.wamens.config.HeliumProfiles;
import net.minecraft.client.MinecraftClient;

public final class HeliumBenchmarkManager {
    public enum Phase {
        IDLE,
        BASELINE,
        HELIUM,
        COMPLETE
    }

    public record Result(double baselineFps, double heliumFps, double baselineFrameMs, double heliumFrameMs, String recommendation) {
    }

    private static Phase phase = Phase.IDLE;
    private static long phaseEndsAt;
    private static long lastSampleAt;
    private static int baselineSamples;
    private static int heliumSamples;
    private static double baselineFpsTotal;
    private static double heliumFpsTotal;
    private static double baselineFrameMsTotal;
    private static double heliumFrameMsTotal;
    private static HeliumConfig.Optimizations backup;
    private static Result result;

    private HeliumBenchmarkManager() {
    }

    public static void start() {
        if (phase != Phase.IDLE && phase != Phase.COMPLETE) {
            return;
        }

        backup = HeliumConfigManager.get().optimizations.copy();
        result = null;
        baselineSamples = 0;
        heliumSamples = 0;
        baselineFpsTotal = 0.0D;
        heliumFpsTotal = 0.0D;
        baselineFrameMsTotal = 0.0D;
        heliumFrameMsTotal = 0.0D;
        lastSampleAt = 0L;
        phase = Phase.BASELINE;
        phaseEndsAt = System.currentTimeMillis() + 15_000L;
        HeliumConfigManager.get().optimizations.enabled = false;
        HeliumConfigManager.get().optimizations.profile = HeliumConfig.Profile.CUSTOM;
        HeliumConfigManager.save();
        HeliumNotifications.show("Helium Benchmark", "Baseline phase started. Move around normally for 15 seconds.");
    }

    public static void cancel() {
        if (backup != null) {
            HeliumConfigManager.get().optimizations = backup.copy();
            HeliumConfigManager.save();
        }

        phase = Phase.IDLE;
        backup = null;
    }

    public static void tick(MinecraftClient client) {
        if (phase == Phase.IDLE || client == null || client.player == null) {
            return;
        }

        long now = System.currentTimeMillis();

        if (now - lastSampleAt >= 250L) {
            lastSampleAt = now;
            sample(client);
        }

        if (now < phaseEndsAt) {
            return;
        }

        if (phase == Phase.BASELINE) {
            HeliumProfiles.applyBalanced(HeliumConfigManager.get().optimizations);
            HeliumConfigManager.get().optimizations.enabled = true;
            HeliumConfigManager.save();
            phase = Phase.HELIUM;
            phaseEndsAt = now + 15_000L;
            HeliumNotifications.show("Helium Benchmark", "Helium phase started. Keep playing for another 15 seconds.");
            return;
        }

        if (phase == Phase.HELIUM) {
            double baselineFps = average(baselineFpsTotal, baselineSamples);
            double heliumFps = average(heliumFpsTotal, heliumSamples);
            double baselineFrameMs = average(baselineFrameMsTotal, baselineSamples);
            double heliumFrameMs = average(heliumFrameMsTotal, heliumSamples);
            result = new Result(baselineFps, heliumFps, baselineFrameMs, heliumFrameMs, recommendProfile(baselineFps, heliumFps, heliumFrameMs));

            if (backup != null) {
                HeliumConfigManager.get().optimizations = backup.copy();
                HeliumConfigManager.save();
            }

            phase = Phase.COMPLETE;
            HeliumNotifications.show("Helium Benchmark", "Benchmark complete. Open the control center to review the result.");
        }
    }

    public static Phase getPhase() {
        return phase;
    }

    public static float getProgress() {
        if (phase == Phase.IDLE || phase == Phase.COMPLETE) {
            return 0.0F;
        }

        long duration = 15_000L;
        long remaining = Math.max(0L, phaseEndsAt - System.currentTimeMillis());
        return 1.0F - (remaining / (float) duration);
    }

    public static Result getResult() {
        return result;
    }

    public static String getPhaseLabel() {
        return switch (phase) {
            case BASELINE -> "Baseline";
            case HELIUM -> "Helium";
            case COMPLETE -> "Complete";
            case IDLE -> "Idle";
        };
    }

    private static void sample(MinecraftClient client) {
        int fps = Math.max(1, client.getCurrentFps());
        double frameMs = 1000.0D / fps;

        if (phase == Phase.BASELINE) {
            baselineSamples++;
            baselineFpsTotal += fps;
            baselineFrameMsTotal += frameMs;
        } else if (phase == Phase.HELIUM) {
            heliumSamples++;
            heliumFpsTotal += fps;
            heliumFrameMsTotal += frameMs;
        }
    }

    private static double average(double total, int samples) {
        return samples <= 0 ? 0.0D : total / samples;
    }

    private static String recommendProfile(double baselineFps, double heliumFps, double heliumFrameMs) {
        if (heliumFps - baselineFps >= 20.0D || heliumFrameMs <= 9.0D) {
            return "Balanced is recommended for this PC.";
        }

        if (baselineFps < 90.0D || heliumFrameMs > 14.0D) {
            return "Extreme is recommended for this PC.";
        }

        return "Balanced is recommended, with Custom tweaks if you prefer visuals.";
    }
}
