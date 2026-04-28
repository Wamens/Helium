package dev.wamens.client;

import dev.wamens.config.HeliumConfig;
import dev.wamens.config.HeliumConfigManager;
import net.minecraft.client.MinecraftClient;

public final class HeliumExperienceManager {
    private static long splashStartedAt = System.currentTimeMillis();
    private static boolean onboardingOpened;
    private static long lastStressToastAt;
    private static String lastProfileToastKey = "";

    private HeliumExperienceManager() {
    }

    public static void onClientStarted() {
        splashStartedAt = System.currentTimeMillis();
        onboardingOpened = false;
        lastStressToastAt = 0L;
        lastProfileToastKey = "";
    }

    public static void onClientTick(MinecraftClient client) {
        if (client == null) {
            return;
        }

        HeliumBenchmarkManager.tick(client);
        maybeOpenOnboarding(client);
        maybeToastStressState(client);
    }

    public static boolean shouldRenderSplash(MinecraftClient client) {
        HeliumConfig.Experience experience = HeliumConfigManager.get().experience;
        return experience.showStartupSplash && client.player != null && System.currentTimeMillis() - splashStartedAt < 5000L;
    }

    public static float getSplashProgress() {
        return Math.min(1.0F, (System.currentTimeMillis() - splashStartedAt) / 5000.0F);
    }

    public static void notifyProfileChange(HeliumConfig.Profile profile) {
        String key = profile.name() + ":" + HeliumConfigManager.get().optimizations.enabled;

        if (key.equals(lastProfileToastKey)) {
            return;
        }

        lastProfileToastKey = key;
        String description = switch (profile) {
            case BALANCED -> "Balanced keeps visuals cleaner while smoothing spikes.";
            case EXTREME -> "Extreme cuts harder for bigger FPS gains.";
            case CUSTOM -> "Custom is active because you've tuned Helium by hand.";
        };
        HeliumNotifications.show("Helium " + profile.name(), description);
    }

    public static void completeOnboarding() {
        HeliumConfigManager.get().experience.firstRun = false;
        HeliumConfigManager.get().experience.onboardingCompleted = true;
        HeliumConfigManager.save();
    }

    public static String recommendedProfile() {
        HeliumClientMetrics.Snapshot snapshot = HeliumClientMetrics.collect(MinecraftClient.getInstance());
        HeliumRenderDiagnostics.State state = HeliumRenderDiagnostics.getState();

        if (snapshot.fps() < 90 || state.uploads() > 8 || state.scheduledTasks() > 24) {
            return "Extreme";
        }

        return "Balanced";
    }

    private static void maybeOpenOnboarding(MinecraftClient client) {
        HeliumConfig.Experience experience = HeliumConfigManager.get().experience;

        if (onboardingOpened || !experience.firstRun || client.player == null || client.currentScreen != null) {
            return;
        }

        onboardingOpened = true;
        client.setScreen(new HeliumOnboardingScreen(null));
    }

    private static void maybeToastStressState(MinecraftClient client) {
        if (client.player == null) {
            return;
        }

        HeliumConfig.Optimizations optimizations = HeliumConfigManager.get().optimizations;
        int fps = Math.max(1, client.getCurrentFps());
        long now = System.currentTimeMillis();

        if (!optimizations.enabled || now - lastStressToastAt < 20_000L) {
            return;
        }

        if (fps <= optimizations.renderPanicFpsThreshold) {
            lastStressToastAt = now;
            HeliumNotifications.show("Helium Stress Mode", "Renderer stress detected. Adaptive cutbacks are active.");
        }
    }
}
