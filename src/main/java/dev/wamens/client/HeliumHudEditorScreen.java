package dev.wamens.client;

import dev.wamens.config.HeliumConfig;
import dev.wamens.config.HeliumConfigManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HeliumHudEditorScreen extends Screen {
    private final Screen parent;
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public HeliumHudEditorScreen(Screen parent) {
        super(Text.literal("Helium HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Toggle Compact / Expanded"), button -> {
            HeliumConfig.Hud hud = HeliumConfigManager.get().hud;
            hud.mode = hud.mode == HeliumConfig.HudMode.COMPACT ? HeliumConfig.HudMode.EXPANDED : HeliumConfig.HudMode.COMPACT;
            HeliumConfigManager.save();
        }).dimensions(centerX - 100, this.height - 56, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
            .dimensions(centerX - 60, this.height - 28, 120, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.renderInGameBackground(context);
        context.fill(0, 0, this.width, this.height, 0x80101824);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFF5FBFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Drag the Helium panel to reposition it."), this.width / 2, 28, 0xFFC5D8EA);
        super.render(context, mouseX, mouseY, deltaTicks);
        HeliumHudRenderer.renderPreview(context, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        if (click.button() == 0 && HeliumHudRenderer.isPointInsideHud(click.x(), click.y())) {
            HeliumConfig.Hud hud = HeliumConfigManager.get().hud;
            dragging = true;
            dragOffsetX = (int) click.x() - hud.x;
            dragOffsetY = (int) click.y() - hud.y;
            return true;
        }

        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging && click.button() == 0) {
            HeliumConfig.Hud hud = HeliumConfigManager.get().hud;
            hud.x = Math.max(4, (int) click.x() - dragOffsetX);
            hud.y = Math.max(4, (int) click.y() - dragOffsetY);
            HeliumConfigManager.save();
            return true;
        }

        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
