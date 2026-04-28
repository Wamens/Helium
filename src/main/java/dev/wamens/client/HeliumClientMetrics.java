package dev.wamens.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.server.MinecraftServer;

import java.util.Locale;

public final class HeliumClientMetrics {
    private static float serverTickRate = 20.0F;
    private static boolean receivedServerTickRate;
    private static long lastWorldTimePacketAt;
    private static float estimatedRemoteTps = -1.0F;

    private HeliumClientMetrics() {
    }

    public static void updateTickRate(float tickRate) {
        serverTickRate = Math.max(1.0F, Math.min(20.0F, tickRate));
        receivedServerTickRate = true;
    }

    public static void updateWorldTimePacket() {
        long now = System.currentTimeMillis();

        if (lastWorldTimePacketAt != 0L) {
            long delta = now - lastWorldTimePacketAt;

            if (delta > 50L && delta < 5000L) {
                float estimate = 20.0F / (delta / 1000.0F);
                estimatedRemoteTps = Math.max(1.0F, Math.min(20.0F, estimate));
            }
        }

        lastWorldTimePacketAt = now;
    }

    public static void reset() {
        serverTickRate = 20.0F;
        receivedServerTickRate = false;
        lastWorldTimePacketAt = 0L;
        estimatedRemoteTps = -1.0F;
    }

    public static Snapshot collect(MinecraftClient client) {
        int fps = client.getCurrentFps();
        String serverIp = resolveServerIp(client);

        if (client.isIntegratedServerRunning()) {
            MinecraftServer server = client.getServer();

            if (server != null) {
                float mspt = server.getAverageTickTime();
                float tps = Math.max(0.0F, Math.min(20.0F, mspt <= 0.0F ? 20.0F : 1000.0F / mspt));
                return new Snapshot(fps, tps, mspt, serverIp, true, true, false);
            }
        }

        float tps = estimatedRemoteTps >= 0.0F
            ? estimatedRemoteTps
            : (receivedServerTickRate ? serverTickRate : -1.0F);
        float mspt = estimatedRemoteTps >= 0.0F ? 1000.0F / Math.max(0.1F, estimatedRemoteTps) : -1.0F;
        return new Snapshot(fps, tps, mspt, serverIp, estimatedRemoteTps >= 0.0F || receivedServerTickRate, estimatedRemoteTps < 0.0F && mspt >= 0.0F, estimatedRemoteTps >= 0.0F);
    }

    private static String resolveServerIp(MinecraftClient client) {
        if (client.isInSingleplayer()) {
            return "Singleplayer";
        }

        ServerInfo serverInfo = client.getCurrentServerEntry();

        if (serverInfo == null) {
            return "Menu";
        }

        if (client.options.hideServerAddress) {
            return "Hidden";
        }

        return serverInfo.address == null || serverInfo.address.isBlank() ? "Unknown" : serverInfo.address;
    }

    public record Snapshot(int fps, float tps, float mspt, String serverIp, boolean hasRemoteTiming, boolean exactMspt, boolean estimatedMspt) {
        public String formatTps() {
            return hasTps() ? String.format(Locale.US, "%.1f", tps) : "N/A";
        }

        public String formatMspt() {
            return hasExactMspt() ? String.format(Locale.US, "%.1f", mspt) : "N/A";
        }

        public boolean hasTps() {
            return tps >= 0.0F;
        }

        public boolean hasExactMspt() {
            return exactMspt && mspt >= 0.0F;
        }

        public boolean hasEstimatedMspt() {
            return estimatedMspt && mspt >= 0.0F;
        }
    }
}
