package dev.cannozdd.fps;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class CannoZddFps implements ClientModInitializer {
    private static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cannozdd_fps.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.cannozdd_fps"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                client.setScreen(new PerformanceScreen(client.currentScreen));
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            String line = "CannoZDD FPS  |  " + MinecraftClient.getCurrentFps();
            drawContext.drawTextWithShadow(client.textRenderer, line, 6, 6, 0xE8F0FF);
        });
    }

    static void applyBoost(MinecraftClient client) {
        client.options.getViewDistance().setValue(6);
        client.options.getSimulationDistance().setValue(4);
        client.options.getParticles().setValue(ParticlesMode.MINIMAL);
        client.player.sendMessage(Text.literal("CannoZDD FPS: Boost profile enabled"), true);
    }

    static void applyBalanced(MinecraftClient client) {
        client.options.getViewDistance().setValue(10);
        client.options.getSimulationDistance().setValue(8);
        client.options.getParticles().setValue(ParticlesMode.ALL);
        client.player.sendMessage(Text.literal("CannoZDD FPS: Balanced profile enabled"), true);
    }

    static void applyQuality(MinecraftClient client) {
        client.options.getViewDistance().setValue(14);
        client.options.getSimulationDistance().setValue(10);
        client.options.getParticles().setValue(ParticlesMode.ALL);
        client.player.sendMessage(Text.literal("CannoZDD FPS: Quality profile enabled"), true);
    }
}
