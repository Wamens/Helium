package dev.wamens.client;

import dev.wamens.config.HeliumConfig;
import dev.wamens.config.HeliumConfigManager;
import dev.wamens.config.HeliumProfiles;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.Locale;

public final class HeliumConfigScreen extends Screen {
    private enum Category {
        HOME("Home"),
        RENDER("Render"),
        ENGINE("Engine"),
        HUD("HUD"),
        ABOUT("About");

        private final String label;

        Category(String label) {
            this.label = label;
        }
    }

    private final Screen parent;
    private Category category = Category.HOME;
    private float introAnimation;

    public HeliumConfigScreen(Screen parent) {
        super(Text.literal("Helium Control Center"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearChildren();
        HeliumConfig config = HeliumConfigManager.get();
        HeliumConfig.Optimizations optimizations = config.optimizations;

        int leftRail = 18;
        int railWidth = 94;
        int contentLeft = leftRail + railWidth + 14;
        int contentWidth = this.width - contentLeft - 20;
        int centerX = contentLeft + (contentWidth / 2);

        int categoryY = 72;

        for (Category value : Category.values()) {
            Category tab = value;
            addDrawableChild(ButtonWidget.builder(tab == category ? Text.literal("[" + tab.label + "]") : Text.literal(tab.label), button -> {
                category = tab;
                clearAndInit();
            }).dimensions(leftRail, categoryY, railWidth, 20).build());
            categoryY += 24;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("HUD Editor"), button -> {
            if (this.client != null) {
                this.client.setScreen(new HeliumHudEditorScreen(this));
            }
        }).dimensions(leftRail, this.height - 56, railWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
            .dimensions(this.width - 92, this.height - 28, 72, 20).build());

        switch (category) {
            case HOME -> initHome(config, optimizations, contentLeft, centerX);
            case RENDER -> initRender(optimizations, contentLeft, centerX);
            case ENGINE -> initEngine(optimizations, contentLeft, centerX);
            case HUD -> initHud(config, contentLeft, centerX);
            case ABOUT -> initAbout(contentLeft, centerX);
        }
    }

    @Override
    public void tick() {
        introAnimation = Math.min(1.0F, introAnimation + 0.08F);
    }

    @Override
    public void close() {
        HeliumConfigManager.save();

        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        renderBackdrop(context);
        renderShell(context);
        super.render(context, mouseX, mouseY, deltaTicks);
        renderLiveCards(context);
    }

    private void initHome(HeliumConfig config, HeliumConfig.Optimizations optimizations, int contentLeft, int centerX) {
        int cardWidth = 160;
        int y = 96;

        addDrawableChild(ButtonWidget.builder(Text.literal("Balanced"), button -> {
            HeliumProfiles.applyBalanced(config.optimizations);
            HeliumConfigManager.save();
            HeliumExperienceManager.notifyProfileChange(HeliumConfig.Profile.BALANCED);
            clearAndInit();
        }).dimensions(contentLeft + 10, y, cardWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Extreme"), button -> {
            HeliumProfiles.applyExtreme(config.optimizations);
            HeliumConfigManager.save();
            HeliumExperienceManager.notifyProfileChange(HeliumConfig.Profile.EXTREME);
            clearAndInit();
        }).dimensions(contentLeft + 182, y, cardWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Run Benchmark"), button -> {
            HeliumBenchmarkManager.start();
            clearAndInit();
        }).dimensions(contentLeft + 354, y, cardWidth, 20).build());

        y += 138;

        addDrawableChild(booleanButton(contentLeft + 10, y, "Optimizations Enabled", optimizations.enabled, value -> {
            optimizations.enabled = value;
            HeliumConfigManager.save();
        }));
        addDrawableChild(booleanButton(contentLeft + 182, y, "Adaptive Render Scaling", optimizations.adaptiveRenderScaling, value -> {
            optimizations.adaptiveRenderScaling = value;
            markCustom();
        }));
        addDrawableChild(booleanButton(contentLeft + 354, y, "Renderer Diagnostics", config.hud.showRendererDiagnostics, value -> {
            config.hud.showRendererDiagnostics = value;
            HeliumConfigManager.save();
        }));

        y += 28;

        addDrawableChild(ButtonWidget.builder(Text.literal("Open Onboarding"), button -> {
            if (this.client != null) {
                this.client.setScreen(new HeliumOnboardingScreen(this));
            }
        }).dimensions(contentLeft + 10, y, cardWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Review Benchmark"), button -> {
            clearAndInit();
        }).dimensions(contentLeft + 182, y, cardWidth, 20).build());

        addDrawableChild(CyclingButtonWidget.onOffBuilder(config.experience.showStartupSplash)
            .build(contentLeft + 354, y, cardWidth, 20, Text.literal("Startup Splash"), (button, value) -> {
                config.experience.showStartupSplash = value;
                HeliumConfigManager.save();
            }));
    }

    private void initRender(HeliumConfig.Optimizations optimizations, int contentLeft, int centerX) {
        int left = contentLeft + 10;
        int right = contentLeft + 182;
        int third = contentLeft + 354;
        int y = 114;

        addDrawableChild(booleanButton(left, y, "Adaptive Particles", optimizations.adaptiveParticles, value -> {
            optimizations.adaptiveParticles = value;
            markCustom();
        }));
        addDrawableChild(booleanButton(right, y, "Particle Frustum Cull", optimizations.particleFrustumCulling, value -> {
            optimizations.particleFrustumCulling = value;
            markCustom();
        }));
        addDrawableChild(booleanButton(third, y, "Particle Distance Cull", optimizations.particleDistanceCulling, value -> {
            optimizations.particleDistanceCulling = value;
            markCustom();
        }));

        y += 28;

        addDrawableChild(new HeliumSliderWidget(left, y, 160, "Particle Threshold", 15.0D, 300.0D, optimizations.particleLowFpsThreshold, value -> {
            optimizations.particleLowFpsThreshold = (int) Math.round(value);
            markCustom();
        }, value -> Integer.toString((int) Math.round(value))));
        addDrawableChild(new HeliumSliderWidget(right, y, 160, "Particle Cull Range", 16.0D, 256.0D, optimizations.particleCullDistance, value -> {
            optimizations.particleCullDistance = value;
            markCustom();
        }, value -> Integer.toString((int) Math.round(value)) + "m"));
        addDrawableChild(new HeliumSliderWidget(third, y, 160, "Entity Cull Range", 16.0D, 256.0D, optimizations.entityCullDistance, value -> {
            optimizations.entityCullDistance = value;
            markCustom();
        }, value -> Integer.toString((int) Math.round(value)) + "m"));

        y += 28;

        addDrawableChild(booleanButton(left, y, "Task Backpressure", optimizations.throttleChunkTaskDispatch, value -> {
            optimizations.throttleChunkTaskDispatch = value;
            markCustom();
        }));
        addDrawableChild(booleanButton(right, y, "Dedupe Chunk Scheduling", optimizations.dedupeChunkRenderScheduling, value -> {
            optimizations.dedupeChunkRenderScheduling = value;
            markCustom();
        }));
        addDrawableChild(booleanButton(third, y, "Smart Display Ticks", optimizations.optimizeRandomDisplayTicks, value -> {
            optimizations.optimizeRandomDisplayTicks = value;
            markCustom();
        }));

        y += 28;

        addDrawableChild(new HeliumSliderWidget(left, y, 160, "Upload Budget", 1.0D, 64.0D, optimizations.chunkUploadQueueBudget, value -> {
            optimizations.chunkUploadQueueBudget = (int) Math.round(value);
            markCustom();
        }, value -> Integer.toString((int) Math.round(value))));
        addDrawableChild(new HeliumSliderWidget(right, y, 160, "Priority Radius", 16.0D, 256.0D, optimizations.prioritizedChunkTaskDistance, value -> {
            optimizations.prioritizedChunkTaskDistance = value;
            markCustom();
        }, value -> Integer.toString((int) Math.round(value)) + "m"));
        addDrawableChild(new HeliumSliderWidget(third, y, 160, "Low Priority Radius", 16.0D, 256.0D, optimizations.lowPriorityChunkTaskDistance, value -> {
            optimizations.lowPriorityChunkTaskDistance = value;
            markCustom();
        }, value -> Integer.toString((int) Math.round(value)) + "m"));
    }

    private void initEngine(HeliumConfig.Optimizations optimizations, int contentLeft, int centerX) {
        int left = contentLeft + 10;
        int right = contentLeft + 182;
        int third = contentLeft + 354;
        int y = 114;

        addDrawableChild(booleanButton(left, y, "Budget Entity Ticks", optimizations.budgetClientEntityTicks, value -> {
            optimizations.budgetClientEntityTicks = value;
            markCustom();
        }));
        addDrawableChild(booleanButton(right, y, "Budget Block Entity Ticks", optimizations.budgetClientBlockEntityTicks, value -> {
            optimizations.budgetClientBlockEntityTicks = value;
            markCustom();
        }));
        addDrawableChild(booleanButton(third, y, "Budget World Events", optimizations.budgetClientWorldEvents, value -> {
            optimizations.budgetClientWorldEvents = value;
            markCustom();
        }));

        y += 28;

        addDrawableChild(new HeliumSliderWidget(left, y, 160, "Entity Tick Range", 16.0D, 256.0D, optimizations.entityTickBudgetDistance, value -> {
            optimizations.entityTickBudgetDistance = value;
            markCustom();
        }, value -> Integer.toString((int) Math.round(value)) + "m"));
        addDrawableChild(new HeliumSliderWidget(right, y, 160, "Block Entity Range", 16.0D, 256.0D, optimizations.blockEntityTickBudgetDistance, value -> {
            optimizations.blockEntityTickBudgetDistance = value;
            markCustom();
        }, value -> Integer.toString((int) Math.round(value)) + "m"));
        addDrawableChild(new HeliumSliderWidget(third, y, 160, "Event Range", 16.0D, 256.0D, optimizations.eventBudgetDistance, value -> {
            optimizations.eventBudgetDistance = value;
            markCustom();
        }, value -> Integer.toString((int) Math.round(value)) + "m"));

        y += 28;

        addDrawableChild(new HeliumSliderWidget(left, y, 160, "Stress FPS", 20.0D, 300.0D, optimizations.entityTickStressFpsThreshold, value -> {
            optimizations.entityTickStressFpsThreshold = (int) Math.round(value);
            markCustom();
        }, value -> Integer.toString((int) Math.round(value))));
        addDrawableChild(new HeliumSliderWidget(right, y, 160, "Panic FPS", 15.0D, 200.0D, optimizations.entityTickPanicFpsThreshold, value -> {
            optimizations.entityTickPanicFpsThreshold = (int) Math.round(value);
            markCustom();
        }, value -> Integer.toString((int) Math.round(value))));
        addDrawableChild(new HeliumSliderWidget(third, y, 160, "Entity Distance Scale", 0.25D, 1.0D, optimizations.entityDistanceScale, value -> {
            optimizations.entityDistanceScale = value;
            markCustom();
        }, value -> String.format(Locale.US, "%.2fx", value)));
    }

    private void initHud(HeliumConfig config, int contentLeft, int centerX) {
        int left = contentLeft + 10;
        int right = contentLeft + 182;
        int third = contentLeft + 354;
        int y = 114;

        addDrawableChild(booleanButton(left, y, "HUD Enabled", config.hud.enabled, value -> {
            config.hud.enabled = value;
            HeliumConfigManager.save();
        }));
        addDrawableChild(booleanButton(right, y, "Background", config.hud.background, value -> {
            config.hud.background = value;
            HeliumConfigManager.save();
        }));
        addDrawableChild(CyclingButtonWidget.builder(mode -> Text.literal("Mode: " + mode.name()), config.hud.mode)
            .values(HeliumConfig.HudMode.values())
            .build(third, y, 160, 20, Text.literal("HUD Mode"), (button, value) -> {
                config.hud.mode = value;
                HeliumConfigManager.save();
            }));

        y += 28;

        addDrawableChild(booleanButton(left, y, "Show FPS", config.hud.showFps, value -> {
            config.hud.showFps = value;
            HeliumConfigManager.save();
        }));
        addDrawableChild(booleanButton(right, y, "Show TPS", config.hud.showTps, value -> {
            config.hud.showTps = value;
            HeliumConfigManager.save();
        }));
        addDrawableChild(booleanButton(third, y, "Show MSPT", config.hud.showMspt, value -> {
            config.hud.showMspt = value;
            HeliumConfigManager.save();
        }));

        y += 28;

        addDrawableChild(ButtonWidget.builder(Text.literal("Open HUD Editor"), button -> {
            if (this.client != null) {
                this.client.setScreen(new HeliumHudEditorScreen(this));
            }
        }).dimensions(left, y, 160, 20).build());
        addDrawableChild(booleanButton(right, y, "Show Server", config.hud.showServerIp, value -> {
            config.hud.showServerIp = value;
            HeliumConfigManager.save();
        }));
        addDrawableChild(booleanButton(third, y, "Show Profile", config.hud.showOptimizationState, value -> {
            config.hud.showOptimizationState = value;
            HeliumConfigManager.save();
        }));
    }

    private void initAbout(int contentLeft, int centerX) {
        int left = contentLeft + 10;
        addDrawableChild(ButtonWidget.builder(Text.literal("Copy Current Recommendation"), button -> {
            HeliumNotifications.show("Helium Recommendation", HeliumExperienceManager.recommendedProfile() + " looks best right now.");
        }).dimensions(left, 114, 160, 20).build());
    }

    private void renderBackdrop(DrawContext context) {
        if (this.client != null && this.client.world != null) {
            this.renderInGameBackground(context);
            context.fill(0, 0, this.width, this.height, 0x9A07111B);
        } else {
            context.fill(0, 0, this.width, this.height, 0xF0101010);
        }
    }

    private void renderShell(DrawContext context) {
        int leftRail = 12;
        int railWidth = 106;
        int contentLeft = leftRail + railWidth + 10;
        int shellAlpha = (int) (255.0F * introAnimation);
        int top = 18;
        int bottom = this.height - 12;

        context.fill(leftRail, top, leftRail + railWidth, bottom, (shellAlpha << 24) | 0x09131C);
        context.fill(leftRail, top, this.width - 12, bottom, (shellAlpha << 24) | 0x081019);
        context.fill(leftRail, top, this.width - 12, top + 2, 0xFF63EFFF);

        context.drawTextWithShadow(this.textRenderer, this.title, contentLeft + 10, 26, 0xFFF5FBFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Premium performance control for Fabric 1.21.11"), contentLeft + 10, 40, 0xFFA9DFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Recommended right now: " + HeliumExperienceManager.recommendedProfile()), contentLeft + 10, 56, 0xFFFFC882);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Current view: " + category.label), contentLeft + 10, 70, categoryColor(category));

        renderHeroCards(context, contentLeft + 10);
        renderFooter(context, contentLeft + 10);
    }

    private void renderHeroCards(DrawContext context, int left) {
        if (category != Category.HOME) {
            return;
        }

        renderCard(context, left, 94, 160, 108, "Balanced", "Cleanest default for most PCs", 0xFF77E8FF, HeliumConfigManager.get().optimizations.profile == HeliumConfig.Profile.BALANCED ? "Active" : "Ready");
        renderCard(context, left + 172, 94, 160, 108, "Extreme", "Best when heavy chunks or lower FPS hit", 0xFFFFBA73, HeliumConfigManager.get().optimizations.profile == HeliumConfig.Profile.EXTREME ? "Active" : "Ready");
        HeliumBenchmarkManager.Result result = HeliumBenchmarkManager.getResult();
        String benchmarkBody = result == null ? "Run a 30s A/B test and get a recommendation" : String.format(Locale.US, "Baseline %.0f FPS -> Helium %.0f FPS", result.baselineFps(), result.heliumFps());
        renderCard(context, left + 344, 94, 170, 108, "Benchmark", benchmarkBody, 0xFF9FD8FF, HeliumBenchmarkManager.getPhase() == HeliumBenchmarkManager.Phase.IDLE ? "Idle" : HeliumBenchmarkManager.getPhaseLabel());
    }

    private void renderLiveCards(DrawContext context) {
        int left = 138;
        int top = this.height - 108;
        HeliumClientMetrics.Snapshot snapshot = HeliumClientMetrics.collect(MinecraftClient.getInstance());
        HeliumRenderDiagnostics.State diagnostics = HeliumRenderDiagnostics.getState();

        renderSmallStatCard(context, left, top, "FPS", Integer.toString(snapshot.fps()), "Live");
        renderSmallStatCard(context, left + 126, top, "Frame", diagnostics.frameMsString() + "ms", diagnostics.workload());
        renderSmallStatCard(context, left + 252, top, "ChunkQ", Integer.toString(diagnostics.scheduledTasks()), diagnostics.uploads() + " uploads");
        renderSmallStatCard(context, left + 378, top, "Profile", HeliumConfigManager.get().optimizations.profile.name(), HeliumExperienceManager.recommendedProfile() + " rec");

        if (category == Category.ABOUT) {
            renderAboutText(context, left, 108);
        } else if (category == Category.HOME && HeliumBenchmarkManager.getResult() != null) {
            renderBenchmarkResult(context, left, 108);
        }
    }

    private void renderAboutText(DrawContext context, int left, int top) {
        String version = FabricLoader.getInstance().getModContainer("helium")
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("unknown");
        context.drawTextWithShadow(this.textRenderer, "Version: " + version, left, top, 0xFFF3FBFF);
        context.drawTextWithShadow(this.textRenderer, "Active profile: " + HeliumConfigManager.get().optimizations.profile.name(), left, top + 14, 0xFFD4E7F8);
        context.drawTextWithShadow(this.textRenderer, "Compatibility: built for vanilla-like 1.21.11 clients", left, top + 28, 0xFFD4E7F8);
        context.drawTextWithShadow(this.textRenderer, "Changelog: premium UI, benchmark mode, HUD editor, splash, onboarding", left, top + 42, 0xFFD4E7F8);
    }

    private void renderBenchmarkResult(DrawContext context, int left, int top) {
        HeliumBenchmarkManager.Result result = HeliumBenchmarkManager.getResult();

        if (result == null) {
            if (HeliumBenchmarkManager.getPhase() != HeliumBenchmarkManager.Phase.IDLE) {
                int percent = Math.min(100, Math.max(0, (int) (HeliumBenchmarkManager.getProgress() * 100.0F)));
                context.drawTextWithShadow(this.textRenderer, "Benchmark: " + HeliumBenchmarkManager.getPhaseLabel() + " " + percent + "%", left, top, 0xFFF3FBFF);
            }
            return;
        }

        context.drawTextWithShadow(this.textRenderer, String.format(Locale.US, "Baseline %.1f FPS / %.1fms", result.baselineFps(), result.baselineFrameMs()), left, top, 0xFFF3FBFF);
        context.drawTextWithShadow(this.textRenderer, String.format(Locale.US, "Helium %.1f FPS / %.1fms", result.heliumFps(), result.heliumFrameMs()), left, top + 14, 0xFFD4E7F8);
        context.drawTextWithShadow(this.textRenderer, result.recommendation(), left, top + 28, 0xFFFFD08A);
    }

    private void renderFooter(DrawContext context, int left) {
        String footer = switch (category) {
            case HOME -> "Use benchmark mode when you're unsure which preset feels best.";
            case RENDER -> "These controls hit chunk, particle, and visual costs the hardest.";
            case ENGINE -> "These controls target CPU-side client work and distant world noise.";
            case HUD -> "Compact mode is cleaner; expanded mode is better for live tuning.";
            case ABOUT -> "Helium keeps exact MSPT for integrated servers and estimates remote timing honestly.";
        };
        context.drawTextWithShadow(this.textRenderer, footer, left, this.height - 28, 0xFFB3C7DA);
    }

    private void renderCard(DrawContext context, int x, int y, int width, int height, String title, String body, int accent, String status) {
        context.fill(x, y, x + width, y + height, 0x78101924);
        context.fill(x, y, x + width, y + 2, accent);
        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 10, 0xFFF6FBFF);
        context.drawTextWithShadow(this.textRenderer, status, x + width - 42, y + 10, accent);
        wrapLine(context, body, x + 10, y + 30, width - 20);
    }

    private void renderSmallStatCard(DrawContext context, int x, int y, String title, String value, String subline) {
        context.fill(x, y, x + 118, y + 48, 0x74101824);
        context.fill(x, y, x + 118, y + 2, 0xFF72E8FF);
        context.drawTextWithShadow(this.textRenderer, title, x + 8, y + 8, 0xFFA3DFFF);
        context.drawTextWithShadow(this.textRenderer, value, x + 8, y + 20, 0xFFF5FBFF);
        context.drawTextWithShadow(this.textRenderer, subline, x + 8, y + 34, 0xFF9AB3C8);
    }

    private void wrapLine(DrawContext context, String text, int x, int y, int width) {
        for (OrderedText line : this.textRenderer.wrapLines(Text.literal(text), width)) {
            context.drawTextWithShadow(this.textRenderer, line, x, y, 0xFFD4E7F8);
            y += 12;
        }
    }

    private CyclingButtonWidget<Boolean> booleanButton(int x, int y, String label, boolean value, java.util.function.Consumer<Boolean> setter) {
        return CyclingButtonWidget.onOffBuilder(value)
            .build(x, y, 160, 20, Text.literal(label), (button, newValue) -> setter.accept(newValue));
    }

    private void markCustom() {
        HeliumConfigManager.get().optimizations.profile = HeliumConfig.Profile.CUSTOM;
        HeliumConfigManager.save();
        HeliumExperienceManager.notifyProfileChange(HeliumConfig.Profile.CUSTOM);
    }

    private static int categoryColor(Category category) {
        return switch (category) {
            case HOME -> 0xFF72E8FF;
            case RENDER -> 0xFFFFB169;
            case ENGINE -> 0xFFE8D97A;
            case HUD -> 0xFFA2D5FF;
            case ABOUT -> 0xFFBBA8FF;
        };
    }
}
