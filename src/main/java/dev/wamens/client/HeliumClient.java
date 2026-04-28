package dev.wamens.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import dev.wamens.config.HeliumConfigManager;
import dev.wamens.config.HeliumProfiles;

public class HeliumClient implements ClientModInitializer {
    private static final KeyBinding HUD_TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(
        new KeyBinding("key.helium.toggle_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F8, KeyBinding.Category.MISC)
    );

    private static final KeyBinding OPTIMIZE_TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(
        new KeyBinding("key.helium.toggle_profile", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F9, KeyBinding.Category.MISC)
    );

    private static final KeyBinding CONFIG_SCREEN_KEY = KeyBindingHelper.registerKeyBinding(
        new KeyBinding("key.helium.open_config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F10, KeyBinding.Category.MISC)
    );

    @Override
    public void onInitializeClient() {
        HeliumConfigManager.load();
        HeliumExperienceManager.onClientStarted();
        if (HeliumConfigManager.get().optimizations.profile == null) {
            HeliumProfiles.applyBalanced(HeliumConfigManager.get().optimizations);
        }
        HeliumCommands.register();
        HudRenderCallback.EVENT.register(HeliumHudRenderer::render);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (HUD_TOGGLE_KEY.wasPressed()) {
                HeliumConfigManager.get().hud.enabled = !HeliumConfigManager.get().hud.enabled;
                HeliumConfigManager.save();
            }

            while (OPTIMIZE_TOGGLE_KEY.wasPressed()) {
                HeliumConfigManager.get().optimizations.enabled = !HeliumConfigManager.get().optimizations.enabled;
                HeliumConfigManager.save();
                HeliumNotifications.show("Helium", HeliumConfigManager.get().optimizations.enabled ? "Optimizations enabled." : "Optimizations disabled.");
            }

            while (CONFIG_SCREEN_KEY.wasPressed()) {
                if (!(client.currentScreen instanceof HeliumConfigScreen)) {
                    try {
                        client.setScreen(new HeliumConfigScreen(client.currentScreen));
                    } catch (Exception exception) {
                        dev.wamens.Helium.LOGGER.error("Failed to open Helium config screen", exception);
                    }
                }
            }

            HeliumRuntimeOptimizer.onClientTick(client);
            HeliumExperienceManager.onClientTick(client);
        });
    }
}
