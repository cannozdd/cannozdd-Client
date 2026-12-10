package dev.can.cannapi;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class CannScreen extends Screen {
    private int page = 0;

    private static final String[] NAMES = {
            "Target HUD", "Target details", "Keystrokes", "CPS counter",
            "Armor HUD", "Potion HUD", "Coordinates", "FPS"
    };

    public CannScreen() {
        super(Text.literal("CannAPI"));
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        renderBackground(c);
        int cx = width / 2;
        int cy = height / 2;
        int left = cx - 205;
        int top = cy - 125;

        c.fill(0, 0, width, height, 0x99090710);
        c.fill(left, top, left + 410, top + 250, 0xF014121B);
        c.fill(left, top, left + 410, top + 2, CannApiClient.accent);
        c.fill(left, top, left + 112, top + 250, 0xFF100E17);

        c.drawTextWithShadow(textRenderer, "CannAPI", left + 15, top + 15, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, "CLIENT  /  1.0.0", left + 15, top + 29, 0xFF9E91B4);
        c.fill(left + 12, top + 48, left + 100, top + 49, 0xFF383242);
        c.drawTextWithShadow(textRenderer, "OVERVIEW", left + 15, top + 61, 0xFFB58CFF);
        c.drawTextWithShadow(textRenderer, "Modules", left + 15, top + 83,
                page == 0 ? 0xFFFFFFFF : 0xFF8D8799);
        c.drawTextWithShadow(textRenderer, "Profile", left + 15, top + 105,
                page == 1 ? 0xFFFFFFFF : 0xFF8D8799);

        c.drawTextWithShadow(textRenderer, "SETTINGS", left + 15, top + 143, 0xFFB58CFF);
        c.drawTextWithShadow(textRenderer, "Accent color", left + 15, top + 164, 0xFFD5D0DE);
        c.fill(left + 15, top + 184, left + 31, top + 200, 0xFFB58CFF);
        c.fill(left + 37, top + 184, left + 53, top + 200, 0xFF79D6C3);
        c.fill(left + 59, top + 184, left + 75, top + 200, 0xFFFFA86B);
        c.drawTextWithShadow(textRenderer, "RIGHT SHIFT", left + 15, top + 222, 0xFF817A8E);

        if (page == 0) {
            c.drawTextWithShadow(textRenderer, "Modules", left + 130, top + 17, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, "Left click: toggle  /  Right click: scale",
                    left + 130, top + 32, 0xFF9E97AA);

            for (int i = 0; i < NAMES.length; i++) {
                int col = i % 2;
                int row = i / 2;
                int x = left + 128 + col * 132;
                int y = top + 56 + row * 43;
                boolean on = enabled(i);

                c.fill(x, y, x + 124, y + 37, 0xFF211E2A);
                c.fill(x, y, x + 2, y + 37, on ? CannApiClient.accent : 0xFF494452);
                c.drawTextWithShadow(textRenderer, NAMES[i], x + 9, y + 6, 0xFFFFFFFF);
                c.drawTextWithShadow(textRenderer, on ? "ON" : "OFF", x + 9, y + 21,
                        on ? 0xFFBDA0FF : 0xFF817A8E);
                c.fill(x + 100, y + 11, x + 116, y + 27,
                        on ? CannApiClient.accent : 0xFF514B5C);
            }
            c.drawTextWithShadow(textRenderer,
                    "Tip: right-click a card to change HUD scale.",
                    left + 130, top + 232, 0xFF8F879B);
        } else {
            c.drawTextWithShadow(textRenderer, "Profile", left + 130, top + 17, 0xFFFFFFFF);
            c.fill(left + 130, top + 49, left + 382, top + 190, 0xFF211E2A);
            c.drawTextWithShadow(textRenderer, "CANNAPI CLIENT", left + 146, top + 67,
                    CannApiClient.accent);
            c.drawTextWithShadow(textRenderer, "Developer", left + 146, top + 96, 0xFF9E97AA);
            c.drawTextWithShadow(textRenderer, "Can", left + 146, top + 111, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, "Minecraft 1.20.1  /  Fabric",
                    left + 146, top + 139, 0xFFD5D0DE);
            c.drawTextWithShadow(textRenderer, "A client toolkit built for clean play.",
                    left + 146, top + 161, 0xFF9E97AA);
        }

        super.render(c, mouseX, mouseY, delta);
    }

    private boolean enabled(int i) {
        return switch (i) {
            case 0 -> CannApiClient.targetHud;
            case 1 -> CannApiClient.targetInfo;
            case 2 -> CannApiClient.keystrokes;
            case 3 -> CannApiClient.cps;
            case 4 -> CannApiClient.armor;
            case 5 -> CannApiClient.effects;
            case 6 -> CannApiClient.coordinates;
            default -> CannApiClient.fps;
        };
    }

    private void toggle(int i) {
        switch (i) {
            case 0 -> CannApiClient.targetHud = !CannApiClient.targetHud;
            case 1 -> CannApiClient.targetInfo = !CannApiClient.targetInfo;
            case 2 -> CannApiClient.keystrokes = !CannApiClient.keystrokes;
            case 3 -> CannApiClient.cps = !CannApiClient.cps;
            case 4 -> CannApiClient.armor = !CannApiClient.armor;
            case 5 -> CannApiClient.effects = !CannApiClient.effects;
            case 6 -> CannApiClient.coordinates = !CannApiClient.coordinates;
            case 7 -> CannApiClient.fps = !CannApiClient.fps;
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int left = width / 2 - 205;
        int top = height / 2 - 125;

        if (mx >= left + 10 && mx <= left + 110 && my >= top + 75 && my <= top + 99) {
            page = 0;
            return true;
        }
        if (mx >= left + 10 && mx <= left + 110 && my >= top + 99 && my <= top + 123) {
            page = 1;
            return true;
        }
        if (mx >= left + 12 && mx <= left + 80 && my >= top + 181 && my <= top + 204) {
            if (mx < left + 35) CannApiClient.accent = 0xFFB58CFF;
            else if (mx < left + 57) CannApiClient.accent = 0xFF79D6C3;
            else CannApiClient.accent = 0xFFFFA86B;
            return true;
        }

        if (page == 0) {
            for (int i = 0; i < NAMES.length; i++) {
                int col = i % 2;
                int row = i / 2;
                int x = left + 128 + col * 132;
                int y = top + 56 + row * 43;
                if (mx >= x && mx <= x + 124 && my >= y && my <= y + 37) {
                    if (button == 1) {
                        CannApiClient.hudScale = CannApiClient.hudScale >= 1.2f
                                ? 0.8f : CannApiClient.hudScale + 0.2f;
                    } else {
                        toggle(i);
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
