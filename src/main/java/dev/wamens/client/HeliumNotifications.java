package dev.wamens.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.text.Text;

public final class HeliumNotifications {
    private HeliumNotifications() {
    }

    public static void show(String title, String body) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client == null) {
            return;
        }

        SystemToast.show(client.getToastManager(), SystemToast.Type.PERIODIC_NOTIFICATION, Text.literal(title), Text.literal(body));
    }
}
