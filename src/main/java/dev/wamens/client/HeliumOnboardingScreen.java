package dev.wamens.client;

import dev.wamens.config.HeliumConfig;
import dev.wamens.config.HeliumConfigManager;
import dev.wamens.config.HeliumProfiles;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HeliumOnboardingScreen extends Screen {
    private final Screen parent;
    private int page;

    public HeliumOnboardingScreen(Screen parent) {
        super(Text.literal("Welcome to Helium"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearChildren();
        int centerX = this.width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal(page == 2 ? "Finish" : "Next"), button -> advance())
            .dimensions(centerX + 8, this.height - 36, 90, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(page == 0 ? "Skip" : "Back"), button -> retreat())
            .dimensions(centerX - 98, this.height - 36, 90, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0xE60A1320);
        context.fill(this.width / 2 - 170, 48, this.width / 2 + 170, this.height - 60, 0xAA08111A);
        context.fill(this.width / 2 - 170, 48, this.width / 2 + 170, 50, 0xFF69E6FF);
        super.render(context, mouseX, mouseY, deltaTicks);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFFF4FAFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(pageTitle()), this.width / 2, 64, 0xFF8BE5FF);

        String[] lines = pageBody().split("\n");
        int y = 92;

        for (String line : lines) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(line), this.width / 2, y, 0xFFD8E8F8);
            y += 14;
        }
    }

    @Override
    public void close() {
        HeliumExperienceManager.completeOnboarding();

        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    private void advance() {
        if (page == 0) {
            HeliumProfiles.applyBalanced(HeliumConfigManager.get().optimizations);
            HeliumConfigManager.save();
        } else if (page == 1) {
            HeliumConfigManager.get().hud.mode = HeliumConfig.HudMode.EXPANDED;
            HeliumConfigManager.save();
        } else {
            close();
            return;
        }

        page++;
        clearAndInit();
    }

    private void retreat() {
        if (page == 0) {
            close();
            return;
        }

        page--;
        clearAndInit();
    }

    private String pageTitle() {
        return switch (page) {
            case 0 -> "Choose your default feel";
            case 1 -> "Understand the profiles";
            default -> "Know what the HUD is telling you";
        };
    }

    private String pageBody() {
        return switch (page) {
            case 0 -> "Balanced is the safest starting point.\nExtreme is for lower-end or chunk-heavy sessions.\nCustom means you've tuned Helium by hand.";
            case 1 -> "Balanced keeps visuals cleaner while smoothing spikes.\nExtreme pushes harder on particles, chunk work, and distant effects.\nHelium will recommend a profile in the control center.";
            default -> "The HUD can run in Compact or Expanded mode.\nUse the HUD editor to drag it anywhere.\nRenderer cards will tell you when chunk pressure or stress is active.";
        };
    }
}
