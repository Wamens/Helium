package dev.wamens.client;

import dev.wamens.config.HeliumConfig;
import dev.wamens.config.HeliumConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.List;

public final class HeliumHudRenderer {
    private static final int[] HELIUM_COLORS = {
        0xFF52F3FF,
        0xFF60E0FF,
        0xFF73C9FF,
        0xFF86B3FF,
        0xFF9C9FFF,
        0xFFB58FFF
    };

    private static int lastHudWidth = 120;
    private static int lastHudHeight = 52;

    private HeliumHudRenderer() {
    }

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        HeliumConfig.Hud hud = HeliumConfigManager.get().hud;

        if (!hud.enabled || client.options.hudHidden || client.player == null) {
            return;
        }

        renderHud(context, client, false);

        if (HeliumExperienceManager.shouldRenderSplash(client)) {
            renderSplash(context, client);
        }
    }

    public static void renderPreview(DrawContext context, int mouseX, int mouseY) {
        renderHud(context, MinecraftClient.getInstance(), true);
    }

    public static boolean isPointInsideHud(double mouseX, double mouseY) {
        HeliumConfig.Hud hud = HeliumConfigManager.get().hud;
        return mouseX >= hud.x - 6 && mouseX <= hud.x + lastHudWidth + 6
            && mouseY >= hud.y - 6 && mouseY <= hud.y + lastHudHeight + 6;
    }

    private static void renderHud(DrawContext context, MinecraftClient client, boolean preview) {
        HeliumConfig.Hud hud = HeliumConfigManager.get().hud;
        HeliumClientMetrics.Snapshot snapshot = HeliumClientMetrics.collect(client);
        HeliumRenderDiagnostics.State diagnostics = HeliumRenderDiagnostics.getState();

        List<Line> lines = hud.mode == HeliumConfig.HudMode.COMPACT
            ? buildCompactLines(snapshot, diagnostics)
            : buildExpandedLines(snapshot, diagnostics);

        int x = hud.x;
        int y = hud.y;
        int titleWidth = drawHeliumTitle(context, client, x + 12, y + 10);
        int bodyY = y + 26;
        int lineHeight = hud.mode == HeliumConfig.HudMode.COMPACT ? 11 : 12;
        int bodyWidth = titleWidth;

        for (Line line : lines) {
            bodyWidth = Math.max(bodyWidth, client.textRenderer.getWidth(line.text()));
        }

        int width = Math.max(150, bodyWidth + 28);
        int height = 32 + (lines.size() * lineHeight) + 10;
        lastHudWidth = width;
        lastHudHeight = height;

        if (hud.background || preview) {
            int shimmer = (int) (18.0D * Math.abs(Math.sin(System.currentTimeMillis() / 800.0D)));
            context.fill(x - 6, y - 6, x + width + 6, y + height + 6, 0x7A08111A);
            context.fill(x - 6, y - 6, x + width + 6, y - 4, 0xFF52F3FF);
            context.fill(x - 4, y - 4, x + width + 4, y + height + 4, 0xA00B1722 + (shimmer << 8));
            context.fill(x + 10, y + 8, x + width - 10, y + 20, 0x221A3A54);
        }

        context.drawTextWithShadow(client.textRenderer, "[LIVE]", x + width - 38, y + 10, 0xFF9CEEFF);
        context.drawTextWithShadow(client.textRenderer, hud.mode == HeliumConfig.HudMode.COMPACT ? "Compact" : "Expanded", x + 12, y + height - 12, 0xFF90AFC9);
        drawHeliumTitle(context, client, x + 12, y + 10);

        for (int index = 0; index < lines.size(); index++) {
            Line line = lines.get(index);
            context.drawTextWithShadow(client.textRenderer, line.prefix(), x + 12, bodyY + (index * lineHeight), line.prefixColor());
            context.drawTextWithShadow(client.textRenderer, line.text(), x + 46, bodyY + (index * lineHeight), line.textColor());
        }

        if (preview) {
            context.drawTextWithShadow(client.textRenderer, "Drag me in the HUD editor", x + 12, y - 16, 0xFFEAF8FF);
        }
    }

    private static void renderSplash(DrawContext context, MinecraftClient client) {
        int centerX = client.getWindow().getScaledWidth() / 2;
        float progress = HeliumExperienceManager.getSplashProgress();
        int alpha = (int) (255.0F * Math.max(0.0F, 1.0F - progress));
        int top = 34;
        int left = centerX - 110;
        int right = centerX + 110;
        context.fill(left, top, right, top + 44, (alpha << 24) | 0x08131E);
        context.fill(left, top, right, top + 2, (alpha << 24) | 0x52F3FF);
        context.drawCenteredTextWithShadow(client.textRenderer, net.minecraft.text.Text.literal("Helium"), centerX, top + 10, (alpha << 24) | 0xF5FBFF);
        context.drawCenteredTextWithShadow(client.textRenderer, net.minecraft.text.Text.literal("Performance profile online"), centerX, top + 24, (alpha << 24) | 0xA9DFFF);
    }

    private static List<Line> buildCompactLines(HeliumClientMetrics.Snapshot snapshot, HeliumRenderDiagnostics.State diagnostics) {
        List<Line> lines = new ArrayList<>();
        lines.add(new Line("[FPS]", Integer.toString(snapshot.fps()), 0xFF7CEEFF, 0xFFF4FBFF));
        lines.add(new Line("[TPS]", snapshot.formatTps(), 0xFF7CEEFF, 0xFFD7E6F5));
        lines.add(new Line("[Q]", diagnostics.scheduledTasks() + " tasks / " + diagnostics.uploads() + " uploads", 0xFFFFC27B, 0xFFD7E6F5));
        lines.add(new Line("[PRO]", HeliumConfigManager.get().optimizations.enabled ? HeliumConfigManager.get().optimizations.profile.name() : "VANILLA", 0xFFA9D7FF, 0xFFD7E6F5));
        return lines;
    }

    private static List<Line> buildExpandedLines(HeliumClientMetrics.Snapshot snapshot, HeliumRenderDiagnostics.State diagnostics) {
        List<Line> lines = new ArrayList<>();
        lines.add(new Line("[FPS]", Integer.toString(snapshot.fps()), 0xFF7CEEFF, 0xFFF4FBFF));
        lines.add(new Line("[TPS]", snapshot.formatTps(), 0xFF7CEEFF, 0xFFD7E6F5));
        lines.add(new Line("[MSP]", formatMspt(snapshot), 0xFF7CEEFF, 0xFFD7E6F5));
        lines.add(new Line("[SRV]", snapshot.serverIp(), 0xFFA9D7FF, 0xFFD7E6F5));
        lines.add(new Line("[PRO]", HeliumConfigManager.get().optimizations.enabled ? HeliumConfigManager.get().optimizations.profile.name() : "VANILLA", 0xFFA9D7FF, 0xFFD7E6F5));
        lines.add(new Line("[WRK]", diagnostics.workload() + " / " + diagnostics.frameMsString() + "ms", 0xFFFFC27B, 0xFFD7E6F5));
        lines.add(new Line("[CHQ]", diagnostics.scheduledTasks() + " task, " + diagnostics.uploads() + " upload", 0xFFFFC27B, 0xFFD7E6F5));
        lines.add(new Line("[ACT]", diagnostics.droppedChunkTasks() + " drop, " + diagnostics.pausedChunkTaskDispatches() + " pause", 0xFFFFC27B, 0xFFD7E6F5));
        return lines;
    }

    private static String formatMspt(HeliumClientMetrics.Snapshot snapshot) {
        if (snapshot.hasExactMspt()) {
            return snapshot.formatMspt();
        }

        if (snapshot.hasEstimatedMspt()) {
            return snapshot.formatMspt() + " est";
        }

        return "N/A";
    }

    private static int drawHeliumTitle(DrawContext context, MinecraftClient client, int x, int y) {
        String title = "Helium";
        int cursorX = x;

        for (int index = 0; index < title.length(); index++) {
            String character = String.valueOf(title.charAt(index));
            int color = HELIUM_COLORS[index % HELIUM_COLORS.length];
            context.drawTextWithShadow(client.textRenderer, character, cursorX, y, color);
            cursorX += client.textRenderer.getWidth(character);
        }

        return cursorX - x;
    }

    private record Line(String prefix, String text, int prefixColor, int textColor) {
    }
}
