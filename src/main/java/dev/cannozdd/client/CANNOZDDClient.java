package dev.cannozdd.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class CANNOZDDClient implements ClientModInitializer {
    private static final int PANEL = 0xB9141824;
    private static final int ACCENT = 0xFF55D6FF;
    private static final int MUTED = 0xFFB8C4D8;

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                renderHud(drawContext, MinecraftClient.getInstance()));
    }

    private static void renderHud(DrawContext context, MinecraftClient client) {
        if (client.options.hudHidden || client.player == null) return;

        int x = 8;
        int y = 8;
        int width = 112;
        int height = 43;

        context.fill(x, y, x + width, y + height, PANEL);
        context.fill(x, y, x + 2, y + height, ACCENT);

        context.drawTextWithShadow(client.textRenderer,
                Text.literal("CANNOZDD").formatted(Formatting.BOLD, Formatting.AQUA),
                x + 8, y + 6, ACCENT);

        String fps = "FPS  " + client.getCurrentFps();
        context.drawTextWithShadow(client.textRenderer,
                Text.literal(fps), x + 8, y + 19, MUTED);

        String coords = String.format("XYZ  %.1f  %.1f  %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ());
        context.drawTextWithShadow(client.textRenderer,
                Text.literal(coords), x + 8, y + 31, MUTED);
    }
}
