package dev.cannozdd.fps;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class PerformanceScreen extends Screen {
    private final Screen parent;

    public PerformanceScreen(Screen parent) {
        super(Text.literal("CannoZDD FPS"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 34;

        addDrawableChild(ButtonWidget.builder(Text.literal("FPS BOOST"), button ->
                CannoZddFps.applyBoost(MinecraftClient.getInstance()))
                .dimensions(center - 100, top, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("BALANCED"), button ->
                CannoZddFps.applyBalanced(MinecraftClient.getInstance()))
                .dimensions(center - 100, top + 26, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("QUALITY"), button ->
                CannoZddFps.applyQuality(MinecraftClient.getInstance()))
                .dimensions(center - 100, top + 52, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), button -> close())
                .dimensions(center - 100, top + 82, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 66, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Choose a profile for your device"), width / 2, height / 2 - 52, 0xAABBDD);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }
}
