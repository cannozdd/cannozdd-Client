package dev.can.cannapi;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;

public final class CannApiClient implements ClientModInitializer {
    public static final String MOD_ID = "cannapi";
    public static final String DEVELOPER = "Can";

    public static boolean targetHud = true;
    public static boolean targetInfo = true;
    public static boolean keystrokes = true;
    public static boolean cps = true;
    public static boolean armor = true;
    public static boolean effects = true;
    public static boolean coordinates = false;
    public static boolean fps = true;
    public static int accent = 0xFFB58CFF;
    public static float hudScale = 1.0f;

    private static KeyBinding menuKey;
    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private static final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private static boolean wasLeft;
    private static boolean wasRight;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cannapi.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.cannapi.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new CannScreen());
            if (client.player == null) return;

            boolean left = client.options.attackKey.isPressed();
            boolean right = client.options.useKey.isPressed();
            long now = System.currentTimeMillis();

            if (left && !wasLeft) leftClicks.addLast(now);
            if (right && !wasRight) rightClicks.addLast(now);
            wasLeft = left;
            wasRight = right;

            prune(leftClicks, now);
            prune(rightClicks, now);
        });

        HudRenderCallback.EVENT.register((context, tickDelta) -> renderHud(context));
    }

    private static void prune(ArrayDeque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.removeFirst();
    }

    private static void renderHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        ctx.getMatrices().push();
        ctx.getMatrices().scale(hudScale, hudScale, 1.0f);

        int x = 8;
        int y = 8;

        if (fps) {
            panel(ctx, x, y, 82, 24);
            label(ctx, "FPS", x + 8, y + 5, 0xFFAAA5B8);
            label(ctx, Integer.toString(mc.getCurrentFps()), x + 43, y + 5, 0xFFFFFFFF);
            y += 29;
        }

        if (coordinates) {
            panel(ctx, x, y, 142, 24);
            label(ctx, String.format("XYZ  %.1f  %.1f  %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()),
                    x + 7, y + 7, 0xFFFFFFFF);
            y += 29;
        }

        if (cps) {
            panel(ctx, x, y, 112, 25);
            label(ctx, "L " + leftClicks.size() + " CPS", x + 8, y + 7, 0xFFFFFFFF);
            label(ctx, "R " + rightClicks.size() + " CPS", x + 60, y + 7, accent);
            y += 30;
        }

        if (keystrokes) {
            int w = 23, gap = 3;
            key(ctx, x + w + gap, y, w, "W", mc.options.forwardKey.isPressed());
            key(ctx, x, y + w + gap, w, "A", mc.options.leftKey.isPressed());
            key(ctx, x + w + gap, y + w + gap, w, "S", mc.options.backKey.isPressed());
            key(ctx, x + (w + gap) * 2, y + w + gap, w, "D", mc.options.rightKey.isPressed());
            key(ctx, x, y + (w + gap) * 2, w * 3 + gap * 2, "SPACE", mc.options.jumpKey.isPressed());
        }

        if (armor) {
            int ax = mc.getWindow().getScaledWidth() / 2 + 94;
            int ay = mc.getWindow().getScaledHeight() - 54;
            for (int i = 3; i >= 0; i--) {
                ItemStack stack = mc.player.getInventory().armor.get(i);
                if (!stack.isEmpty()) {
                    ctx.drawItem(stack, ax, ay);
                    ctx.drawItemInSlot(mc.textRenderer, stack, ax, ay);
                }
                ax += 18;
            }
        }

        if (effects && !mc.player.getStatusEffects().isEmpty()) {
            int ex = mc.getWindow().getScaledWidth() - 112;
            int ey = 8;
            for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
                panel(ctx, ex, ey, 104, 23);
                String name = effect.getEffectType().getName().getString();
                 int ticks = effect.getDuration();
                String time = ticks < 0 ? "∞" : String.format("%d:%02d", ticks / 1200, (ticks / 20) % 60);
                label(ctx, name.length() > 12 ? name.substring(0, 12) : name, ex + 6, ey + 6, 0xFFFFFFFF);
                label(ctx, time, ex + 6, ey + 14, accent);
                ey += 27;
            }
        }

        if (targetHud || targetInfo) {
            EntityHitResult hit = mc.crosshairTarget instanceof EntityHitResult e ? e : null;
            Entity entity = hit == null ? null : hit.getEntity();
            if (entity instanceof PlayerEntity player) {
                int tx = mc.getWindow().getScaledWidth() - 150;
                int ty = mc.getWindow().getScaledHeight() / 2 + 20;
                panel(ctx, tx, ty, 142, 54);
                label(ctx, player.getName().getString(), tx + 8, ty + 7, 0xFFFFFFFF);

                if (targetHud) {
                    float health = Math.max(0.0f, player.getHealth());
                    float maxHealth = Math.max(1.0f, player.getMaxHealth());
                    ctx.fill(tx + 8, ty + 23, tx + 134, ty + 29, 0xFF35313F);
                    ctx.fill(tx + 8, ty + 23,
                            tx + 8 + (int)(126 * Math.min(1.0f, health / maxHealth)),
                            ty + 29, accent);
                    label(ctx, String.format("%.1f HP", health), tx + 8, ty + 36, 0xFFFFFFFF);
                }
                if (targetInfo) label(ctx, "ARMOR " + player.getArmor(), tx + 83, ty + 36, 0xFFD6C6FF);
            }
        }

        ctx.getMatrices().pop();
    }

    private static void panel(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, 0xD91A1822);
        c.fill(x, y, x + w, y + 1, accent);
        c.fill(x, y + h - 1, x + w, y + h, 0xFF383242);
    }

    private static void label(DrawContext c, String text, int x, int y, int color) {
        c.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x, y, color);
    }

    private static void key(DrawContext c, int x, int y, int w, String text, boolean down) {
        c.fill(x, y, x + w, y + 23, down ? accent : 0xD91A1822);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, text,
                x + w / 2, y + 8, down ? 0xFF17131F : 0xFFFFFFFF);
    }
}
