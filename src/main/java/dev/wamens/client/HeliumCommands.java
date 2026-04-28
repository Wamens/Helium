package dev.wamens.client;

import com.mojang.brigadier.arguments.BoolArgumentType;
import dev.wamens.Helium;
import com.mojang.brigadier.context.CommandContext;
import dev.wamens.config.HeliumConfigManager;
import dev.wamens.config.HeliumProfiles;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class HeliumCommands {
    private HeliumCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
            ClientCommandManager.literal("helium")
                .executes(context -> sendStatus(context))
                .then(ClientCommandManager.literal("hud")
                    .executes(context -> setHudEnabled(context, !HeliumConfigManager.get().hud.enabled))
                    .then(ClientCommandManager.argument("enabled", BoolArgumentType.bool())
                        .executes(context -> setHudEnabled(context, BoolArgumentType.getBool(context, "enabled")))))
                .then(ClientCommandManager.literal("optimize")
                    .executes(context -> setOptimizationsEnabled(context, !HeliumConfigManager.get().optimizations.enabled))
                    .then(ClientCommandManager.argument("enabled", BoolArgumentType.bool())
                        .executes(context -> setOptimizationsEnabled(context, BoolArgumentType.getBool(context, "enabled")))))
                .then(ClientCommandManager.literal("reload")
                    .executes(context -> reload(context)))
                .then(ClientCommandManager.literal("save")
                    .executes(context -> save(context)))
                .then(ClientCommandManager.literal("config")
                    .executes(context -> openConfig(context)))
                .then(ClientCommandManager.literal("benchmark")
                    .executes(context -> startBenchmark(context)))
                .then(ClientCommandManager.literal("onboarding")
                    .executes(context -> openOnboarding(context)))
                .then(ClientCommandManager.literal("profile")
                    .then(ClientCommandManager.literal("balanced")
                        .executes(context -> setBalancedProfile(context)))
                    .then(ClientCommandManager.literal("extreme")
                        .executes(context -> setExtremeProfile(context))))
        ));
    }

    private static int sendStatus(CommandContext<FabricClientCommandSource> context) {
        context.getSource().sendFeedback(Text.literal(
            "Helium HUD: " + enabledDisabled(HeliumConfigManager.get().hud.enabled)
                + " | Optimizations: " + enabledDisabled(HeliumConfigManager.get().optimizations.enabled)
        ));
        return 1;
    }

    private static int setHudEnabled(CommandContext<FabricClientCommandSource> context, boolean enabled) {
        HeliumConfigManager.get().hud.enabled = enabled;
        HeliumConfigManager.save();
        context.getSource().sendFeedback(Text.literal("Helium HUD " + enabledDisabled(enabled) + "."));
        return 1;
    }

    private static int setOptimizationsEnabled(CommandContext<FabricClientCommandSource> context, boolean enabled) {
        HeliumConfigManager.get().optimizations.enabled = enabled;
        HeliumConfigManager.save();
        context.getSource().sendFeedback(Text.literal("Helium optimizations " + enabledDisabled(enabled) + "."));
        return 1;
    }

    private static int reload(CommandContext<FabricClientCommandSource> context) {
        HeliumConfigManager.load();
        context.getSource().sendFeedback(Text.literal("Reloaded Helium config."));
        return 1;
    }

    private static int save(CommandContext<FabricClientCommandSource> context) {
        HeliumConfigManager.save();
        context.getSource().sendFeedback(Text.literal("Saved Helium config."));
        return 1;
    }

    private static int openConfig(CommandContext<FabricClientCommandSource> context) {
        MinecraftClient client = context.getSource().getClient();
        try {
            client.setScreen(new HeliumConfigScreen(client.currentScreen));
        } catch (Exception exception) {
            Helium.LOGGER.error("Failed to open Helium config screen", exception);
            context.getSource().sendError(Text.literal("Helium failed to open its config screen. Check the log for details."));
        }
        return 1;
    }

    private static int setBalancedProfile(CommandContext<FabricClientCommandSource> context) {
        HeliumProfiles.applyBalanced(HeliumConfigManager.get().optimizations);
        HeliumConfigManager.save();
        HeliumExperienceManager.notifyProfileChange(dev.wamens.config.HeliumConfig.Profile.BALANCED);
        context.getSource().sendFeedback(Text.literal("Helium profile set to Balanced."));
        return 1;
    }

    private static int setExtremeProfile(CommandContext<FabricClientCommandSource> context) {
        HeliumProfiles.applyExtreme(HeliumConfigManager.get().optimizations);
        HeliumConfigManager.save();
        HeliumExperienceManager.notifyProfileChange(dev.wamens.config.HeliumConfig.Profile.EXTREME);
        context.getSource().sendFeedback(Text.literal("Helium profile set to Extreme."));
        return 1;
    }

    private static int startBenchmark(CommandContext<FabricClientCommandSource> context) {
        HeliumBenchmarkManager.start();
        context.getSource().sendFeedback(Text.literal("Helium benchmark started. Keep moving around for about 30 seconds."));
        return 1;
    }

    private static int openOnboarding(CommandContext<FabricClientCommandSource> context) {
        MinecraftClient client = context.getSource().getClient();
        client.setScreen(new HeliumOnboardingScreen(client.currentScreen));
        return 1;
    }

    private static String enabledDisabled(boolean enabled) {
        return enabled ? "enabled" : "disabled";
    }
}
