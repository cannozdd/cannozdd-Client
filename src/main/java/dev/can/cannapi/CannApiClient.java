package dev.can.cannapi;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Properties;

public final class CannApiClient implements ClientModInitializer {
    public static final String MOD_ID = "cannapi";
    public static final String DEVELOPER = "CannAPI";

    public static boolean targetHud = true;
    public static boolean targetInfo = true;
    public static boolean keystrokes = true;
    public static boolean cps = true;
    public static boolean armor = true;
    public static boolean effects = true;
    public static boolean coordinates = false;
    public static boolean fps = true;
    public static boolean greenTrail = true;
    public static boolean critSound = true;
    public static int trailColor = 0;
    public static float critVolume = 0.75f;
    public static int accent = 0xFFB58CFF;
    public static float hudScale = 1.0f;

    public static final String[] HUD_NAMES = {"FPS", "Coordinates", "CPS", "Keystrokes", "Armor", "Effects", "Target HUD", "Crosshair", "Ping", "Speed", "Direction", "Biome", "Clock", "Server", "Dimension", "Health", "Hunger", "Saturation", "Held Item", "Durability", "Memory", "Java", "Weather", "World Time", "Yaw", "Pitch", "Session", "Totems", "Potions", "Watermark"};
    public static final boolean[] HUD_ENABLED = new boolean[30];
    private static final long SESSION_START = System.currentTimeMillis();
    private static final int[] DEFAULT_X = {8,8,8,8,-1,-1,-1,-1,8,8,8,8,8,8,8,8,8,8,8,8,8,8,8,8,8,8,8,8,8,8};
    private static final int[] DEFAULT_Y = {8,37,66,95,-1,8,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1};
    private static final int[] HUD_X = DEFAULT_X.clone();
    private static final int[] HUD_Y = DEFAULT_Y.clone();
    private static final float[][] TRAIL_COLORS = {
            {0.12f, 1.0f, 0.28f},
            {0.15f, 0.75f, 1.0f},
            {0.75f, 0.25f, 1.0f},
            {1.0f, 0.55f, 0.12f},
            {1.0f, 0.25f, 0.42f}
    };

    private static KeyBinding menuKey;
    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private static final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private static boolean wasLeft;
    private static boolean wasRight;
    private static int trailTicks;
    private static float targetHealthSmooth = -1.0f;
    private static float targetHudAnim = 0.0f;
    private static String lastTargetName = "";
    private static Identifier lastTargetSkin;
    private static int lastTargetArmor;
    private static float lastTargetDistance;

    @Override
    public void onInitializeClient() {
        loadSettings();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cannapi.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.cannapi.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new CannScreen());
            if (client.player == null || client.world == null) return;

            boolean left = client.options.attackKey.isPressed();
            boolean right = client.options.useKey.isPressed();
            long now = System.currentTimeMillis();

            if (left && !wasLeft) leftClicks.addLast(now);
            if (right && !wasRight) rightClicks.addLast(now);
            wasLeft = left;
            wasRight = right;
            prune(leftClicks, now);
            prune(rightClicks, now);

            if (greenTrail && client.player.getVelocity().horizontalLengthSquared() > 0.008
                    && client.player.isOnGround() && ++trailTicks % 2 == 0) {
                spawnTrail(client);
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (critSound && world.isClient && player == MinecraftClient.getInstance().player
                    && player.fallDistance > 0.0f && !player.isOnGround()
                    && !player.isClimbing() && !player.isTouchingWater()
                    && !player.hasVehicle() && !player.isSprinting()) {
                player.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, critVolume, 1.0f);
            }
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register((context, tickDelta) -> renderHud(context));
    }

    private static void spawnTrail(MinecraftClient client) {
        int index = Math.floorMod(trailColor, TRAIL_COLORS.length);
        float[] rgb = TRAIL_COLORS[index];
        float yaw = (float) Math.toRadians(client.player.getYaw());
        double x = client.player.getX() - Math.sin(yaw) * 0.34;
        double z = client.player.getZ() + Math.cos(yaw) * 0.34;
        client.world.addParticle(new DustParticleEffect(new Vector3f(rgb[0], rgb[1], rgb[2]), 0.8f),
                x, client.player.getY() + 0.12, z, 0.0, 0.025, 0.0);
    }

    private static void prune(ArrayDeque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.removeFirst();
    }

    public static boolean isHudEnabled(int id) {
        return switch (id) {
            case 0 -> fps; case 1 -> coordinates; case 2 -> cps; case 3 -> keystrokes;
            case 4 -> armor; case 5 -> effects; case 6 -> targetHud || targetInfo;
            default -> id >= 7 && id < HUD_ENABLED.length && HUD_ENABLED[id];
        };
    }

    public static void setHudEnabled(int id, boolean value) {
        if (id < 0 || id >= HUD_ENABLED.length) return;
        switch (id) {
            case 0 -> fps = value; case 1 -> coordinates = value; case 2 -> cps = value;
            case 3 -> keystrokes = value; case 4 -> armor = value; case 5 -> effects = value;
            case 6 -> { targetHud = value; targetInfo = value; }
            default -> HUD_ENABLED[id] = value;
        }
        saveSettings();
    }

    public static String hudValue(int id) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return HUD_NAMES[id];
        return switch (id) {
            case 8 -> "PING  " + (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null ? mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency() + " ms" : "--");
            case 9 -> String.format("SPEED  %.2f m/s", Math.sqrt(mc.player.getVelocity().horizontalLengthSquared()) * 20.0);
            case 10 -> "DIRECTION  " + directionName(mc.player.getYaw());
            case 11 -> "BIOME  " + mc.world.getRegistryKey().getValue().getPath();
            case 12 -> "CLOCK  " + java.time.LocalTime.now().withNano(0);
            case 13 -> "SERVER  " + (mc.getCurrentServerEntry() == null ? "Singleplayer" : mc.getCurrentServerEntry().address);
            case 14 -> "DIMENSION  " + mc.world.getRegistryKey().getValue().getPath();
            case 15 -> String.format("HEALTH  %.1f", mc.player.getHealth());
            case 16 -> "HUNGER  " + mc.player.getHungerManager().getFoodLevel();
            case 17 -> String.format("SATURATION  %.1f", mc.player.getHungerManager().getSaturationLevel());
            case 18 -> "ITEM  " + mc.player.getMainHandStack().getName().getString();
            case 19 -> "DURABILITY  " + durabilityText(mc.player.getMainHandStack());
            case 20 -> "MEMORY  " + (Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1048576L + " MB";
            case 21 -> "JAVA  " + System.getProperty("java.version");
            case 22 -> "WEATHER  " + (mc.world.isRaining() ? "Rain" : "Clear");
            case 23 -> "WORLD TIME  " + (mc.world.getTimeOfDay()%24000L);
            case 24 -> String.format("YAW  %.1f", mc.player.getYaw());
            case 25 -> String.format("PITCH  %.1f", mc.player.getPitch());
            case 26 -> "SESSION  " + ((System.currentTimeMillis()-SESSION_START)/60000L) + " min";
            case 27 -> "TOTEMS  " + countItem(mc, net.minecraft.item.Items.TOTEM_OF_UNDYING);
            case 28 -> "POTIONS  " + countPotions(mc);
            case 29 -> "CANNAPI  1.2";
            default -> HUD_NAMES[id];
        };
    }
    private static String directionName(float yaw) {
        float a=(yaw%360+360)%360; return a<45||a>=315?"S":a<135?"W":a<225?"N":"E";
    }
    private static String durabilityText(ItemStack s) {
        return s.isEmpty()||!s.isDamageable()?"--":(s.getMaxDamage()-s.getDamage())+"/"+s.getMaxDamage();
    }
    private static int countItem(MinecraftClient mc, net.minecraft.item.Item item) {
        int n=0; for(ItemStack s:mc.player.getInventory().main) if(s.isOf(item)) n+=s.getCount(); return n;
    }
    private static int countPotions(MinecraftClient mc) {
        int n=0; for(ItemStack s:mc.player.getInventory().main) if(s.getItem() instanceof net.minecraft.item.PotionItem) n+=s.getCount(); return n;
    }

    public static int getHudX(int id, int screenWidth) {
        if (HUD_X[id] >= 0) return HUD_X[id];
        return switch (id) {
            case 4 -> screenWidth / 2 + 94;
            case 5 -> screenWidth - 112;
            case 6 -> screenWidth - 190;
            default -> DEFAULT_X[id];
        };
    }

    public static int getHudY(int id, int screenHeight) {
        if (HUD_Y[id] >= 0) return HUD_Y[id];
        return switch (id) {
            case 4 -> screenHeight - 54;
            case 6 -> screenHeight / 2 - 38;
            default -> id >= 8 ? 8 + (id - 8) * 24 : DEFAULT_Y[id];
        };
    }

    public static void setHudPosition(int id, int x, int y) {
        HUD_X[id] = x;
        HUD_Y[id] = y;
    }

    public static void saveSettings() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null) return;
        Properties p = new Properties();
        p.setProperty("greenTrail", Boolean.toString(greenTrail));
        p.setProperty("trailColor", Integer.toString(trailColor));
        p.setProperty("critSound", Boolean.toString(critSound));
        p.setProperty("critVolume", Float.toString(critVolume));
        p.setProperty("accent", Integer.toString(accent));
        for (int i = 0; i < HUD_NAMES.length; i++) {
            p.setProperty("hud." + i + ".x", Integer.toString(HUD_X[i]));
            p.setProperty("hud." + i + ".y", Integer.toString(HUD_Y[i]));
        }
        for (int i = 7; i < HUD_ENABLED.length; i++) p.setProperty("enabled.widget." + i, Boolean.toString(HUD_ENABLED[i]));
        p.setProperty("enabled.fps", Boolean.toString(fps));
        p.setProperty("enabled.coordinates", Boolean.toString(coordinates));
        p.setProperty("enabled.cps", Boolean.toString(cps));
        p.setProperty("enabled.keystrokes", Boolean.toString(keystrokes));
        p.setProperty("enabled.armor", Boolean.toString(armor));
        p.setProperty("enabled.effects", Boolean.toString(effects));
        p.setProperty("enabled.targetHud", Boolean.toString(targetHud));
        p.setProperty("enabled.targetInfo", Boolean.toString(targetInfo));
        try {
            Path file = mc.runDirectory.toPath().resolve("config").resolve("cannapi.properties");
            Files.createDirectories(file.getParent());
            try (var out = Files.newOutputStream(file)) {
                p.store(out, "CannAPI client settings");
            }
        } catch (IOException ignored) {
        }
    }

    private static void loadSettings() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Properties p = new Properties();
        try {
            Path file = mc.runDirectory.toPath().resolve("config").resolve("cannapi.properties");
            if (Files.exists(file)) {
                try (var in = Files.newInputStream(file)) {
                    p.load(in);
                }
            }
        } catch (IOException ignored) {
        }
        greenTrail = Boolean.parseBoolean(p.getProperty("greenTrail", "true"));
        trailColor = parseInt(p, "trailColor", 0);
        critSound = Boolean.parseBoolean(p.getProperty("critSound", "true"));
        critVolume = MathHelper.clamp(parseFloat(p, "critVolume", 0.75f), 0.0f, 1.0f);
        accent = parseInt(p, "accent", 0xFFB58CFF);
        for (int i = 0; i < HUD_NAMES.length; i++) {
            HUD_X[i] = parseInt(p, "hud." + i + ".x", DEFAULT_X[i]);
            HUD_Y[i] = parseInt(p, "hud." + i + ".y", DEFAULT_Y[i]);
        }
        for (int i = 7; i < HUD_ENABLED.length; i++) HUD_ENABLED[i] = Boolean.parseBoolean(p.getProperty("enabled.widget." + i, "false"));
        fps = Boolean.parseBoolean(p.getProperty("enabled.fps", "true"));
        coordinates = Boolean.parseBoolean(p.getProperty("enabled.coordinates", "false"));
        cps = Boolean.parseBoolean(p.getProperty("enabled.cps", "true"));
        keystrokes = Boolean.parseBoolean(p.getProperty("enabled.keystrokes", "true"));
        armor = Boolean.parseBoolean(p.getProperty("enabled.armor", "true"));
        effects = Boolean.parseBoolean(p.getProperty("enabled.effects", "true"));
        targetHud = Boolean.parseBoolean(p.getProperty("enabled.targetHud", "true"));
        targetInfo = Boolean.parseBoolean(p.getProperty("enabled.targetInfo", "true"));
    }

    private static int parseInt(Properties p, String key, int fallback) {
        try { return Integer.parseInt(p.getProperty(key, Integer.toString(fallback))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static float parseFloat(Properties p, String key, float fallback) {
        try { return Float.parseFloat(p.getProperty(key, Float.toString(fallback))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static void renderHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        if (fps) {
            int x = getHudX(0, sw), y = getHudY(0, sh);
            panel(ctx, x, y, 82, 25);
            label(ctx, "FPS", x + 8, y + 8, 0xFFAAA5B8);
            label(ctx, Integer.toString(mc.getCurrentFps()), x + 43, y + 8, 0xFFFFFFFF);
        }

        if (coordinates) {
            int x = getHudX(1, sw), y = getHudY(1, sh);
            panel(ctx, x, y, 142, 25);
            label(ctx, String.format("XYZ  %.1f  %.1f  %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()), x + 7, y + 8, 0xFFFFFFFF);
        }

        if (cps) {
            int x = getHudX(2, sw), y = getHudY(2, sh);
            panel(ctx, x, y, 112, 25);
            label(ctx, "L " + leftClicks.size() + " CPS", x + 8, y + 8, 0xFFFFFFFF);
            label(ctx, "R " + rightClicks.size() + " CPS", x + 60, y + 8, accent);
        }

        if (keystrokes) {
            int x = getHudX(3, sw), y = getHudY(3, sh);
            int w = 23, gap = 3;
            key(ctx, x + w + gap, y, w, "W", mc.options.forwardKey.isPressed());
            key(ctx, x, y + w + gap, w, "A", mc.options.leftKey.isPressed());
            key(ctx, x + w + gap, y + w + gap, w, "S", mc.options.backKey.isPressed());
            key(ctx, x + (w + gap) * 2, y + w + gap, w, "D", mc.options.rightKey.isPressed());
            key(ctx, x, y + (w + gap) * 2, w * 3 + gap * 2, "SPACE", mc.options.jumpKey.isPressed());
        }

        if (armor) {
            int ax = getHudX(4, sw), ay = getHudY(4, sh);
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
            int ex = getHudX(5, sw), ey = getHudY(5, sh);
            for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
                panel(ctx, ex, ey, 104, 25);
                String name = effect.getEffectType().getName().getString();
                int ticks = effect.getDuration();
                String time = ticks < 0 ? "∞" : String.format("%d:%02d", ticks / 1200, (ticks / 20) % 60);
                label(ctx, name.length() > 12 ? name.substring(0, 12) : name, ex + 6, ey + 5, 0xFFFFFFFF);
                label(ctx, time, ex + 6, ey + 14, accent);
                ey += 29;
            }
        }

        if (HUD_ENABLED[7]) drawCrosshair(ctx, sw / 2, sh / 2);
        EntityHitResult hit = mc.crosshairTarget instanceof EntityHitResult e ? e : null;
        Entity entity = hit == null ? null : hit.getEntity();
        PlayerEntity target = entity instanceof PlayerEntity p ? p : null;
        if (target != null) {
            String currentTargetName = target.getName().getString();
            if (!currentTargetName.equals(lastTargetName)) targetHealthSmooth = target.getHealth();
            lastTargetName = currentTargetName;
            targetHealthSmooth = targetHealthSmooth < 0 ? target.getHealth()
                    : MathHelper.lerp(0.24f, targetHealthSmooth, target.getHealth());
            lastTargetArmor = target.getArmor();
            lastTargetDistance = target.distanceTo(mc.player);
            if (target instanceof AbstractClientPlayerEntity remotePlayer) {
                lastTargetSkin = remotePlayer.getSkinTexture();
            }
            targetHudAnim = MathHelper.lerp(0.24f, targetHudAnim, 1.0f);
        } else {
            targetHudAnim = MathHelper.lerp(0.16f, targetHudAnim, 0.0f);
        }

        if ((targetHud || targetInfo) && targetHudAnim > 0.015f && !lastTargetName.isEmpty()) {
            float anim = MathHelper.clamp(targetHudAnim, 0.0f, 1.0f);
            int tx = getHudX(6, sw) + (int)((1.0f - anim) * 18.0f);
            int ty = getHudY(6, sh);
            int panelColor = withAlpha(0xFF11131D, anim * 0.94f);
            int edgeColor = withAlpha(accent, anim);
            int textColor = withAlpha(0xFFFFFFFF, anim);
            ctx.fill(tx + 2, ty + 3, tx + 180, ty + 78, withAlpha(0xFF000000, anim * 0.38f));
            ctx.fill(tx, ty, tx + 178, ty + 76, panelColor);
            ctx.fill(tx, ty, tx + 178, ty + 2, edgeColor);
            ctx.fill(tx, ty + 74, tx + 178, ty + 76, withAlpha(0xFF555064, anim));

            if (lastTargetSkin != null && anim > 0.78f) {
                ctx.fill(tx + 9, ty + 10, tx + 43, ty + 44, withAlpha(0xFF292637, anim));
                ctx.drawTexture(lastTargetSkin, tx + 14, ty + 15, 24, 24,
                        8, 8, 8, 8, 64, 64);
                ctx.drawTexture(lastTargetSkin, tx + 14, ty + 15, 24, 24,
                        40, 8, 8, 8, 64, 64);
            }

            String shownName = lastTargetName.length() > 16 ? lastTargetName.substring(0, 16) : lastTargetName;
            label(ctx, shownName, tx + 52, ty + 10, textColor);
            label(ctx, String.format("%.1f HP", Math.max(0.0f, targetHealthSmooth)), tx + 52, ty + 25, withAlpha(0xFFBDEFCF, anim));
            label(ctx, "ARMOR  " + lastTargetArmor, tx + 52, ty + 41, withAlpha(0xFFD9C8FF, anim));
            label(ctx, String.format("%.1fm", lastTargetDistance), tx + 133, ty + 41, withAlpha(0xFFB6B0C3, anim));

            if (targetHud) {
                ctx.fill(tx + 9, ty + 56, tx + 169, ty + 63, withAlpha(0xFF35313F, anim));
                int barWidth = (int)(160 * MathHelper.clamp(targetHealthSmooth / 20.0f, 0.0f, 1.0f));
                if (barWidth > 0) {
                    ctx.fill(tx + 9, ty + 56, tx + 9 + barWidth, ty + 63, withAlpha(0xFF5BD895, anim));
                    ctx.fill(tx + 9, ty + 56, tx + 9 + barWidth, ty + 58, withAlpha(0xFFB6FFD0, anim));
                }
            }
        } else if (targetHudAnim < 0.02f) {
            lastTargetName = "";
            targetHealthSmooth = -1.0f;
            lastTargetSkin = null;
        }
        for (int id = 8; id < HUD_NAMES.length; id++) {
            if (!HUD_ENABLED[id]) continue;
            String value = hudValue(id);
            int x = getHudX(id, sw), y = getHudY(id, sh);
            int w = Math.min(220, Math.max(76, mc.textRenderer.getWidth(value) + 16));
            panel(ctx, x, y, w, 22);
            label(ctx, value, x + 8, y + 7, 0xFFFFFFFF);
        }
    }

    private static int withAlpha(int color, float alpha) {
        int a = MathHelper.clamp((int)(alpha * 255.0f), 0, 255);
        return (a << 24) | (color & 0x00FFFFFF);
    }

    private static void drawCrosshair(DrawContext c, int x, int y) {
        int color = accent;
        c.fill(x-1,y-7,x+1,y-2,color); c.fill(x-1,y+2,x+1,y+7,color);
        c.fill(x-7,y-1,x-2,y+1,color); c.fill(x+2,y-1,x+7,y+1,color);
        c.fill(x-1,y-1,x+1,y+1,0xFFFFFFFF);
    }

    private static void panel(DrawContext c, int x, int y, int w, int h) {
        c.fill(x + 1, y + 2, x + w + 1, y + h + 2, 0x65000000);
        c.fill(x, y, x + w, y + h, 0xE51A1822);
        c.fill(x, y, x + w, y + 2, accent);
        c.fill(x, y + h - 1, x + w, y + h, 0xFF383242);
    }

    private static void label(DrawContext c, String text, int x, int y, int color) {
        c.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x, y, color);
    }

    private static void key(DrawContext c, int x, int y, int w, String text, boolean down) {
        c.fill(x + 1, y + 2, x + w + 1, y + 25, 0x65000000);
        c.fill(x, y, x + w, y + 23, down ? accent : 0xD91A1822);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, text,
                x + w / 2, y + 8, down ? 0xFF17131F : 0xFFFFFFFF);
    }
}