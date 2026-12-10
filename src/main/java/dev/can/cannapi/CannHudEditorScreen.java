package dev.can.cannapi;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class CannHudEditorScreen extends Screen {
    private int dragging = -1;
    private int dragOffsetX;
    private int dragOffsetY;

    private static final String[] NAMES = {
            "FPS", "Coordinates", "CPS", "Keystrokes", "Armor",
            "Effects", "Target HUD"
    };

    public CannHudEditorScreen() {
        super(Text.literal("CannAPI HUD Editor"));
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        renderBackground(c);
        c.fill(0, 0, width, height, 0xA0080710);
        c.fill(12, 12, width - 12, 42, 0xF0181521);
        c.fill(12, 12, width - 12, 14, CannApiClient.accent);
        c.drawTextWithShadow(textRenderer, "HUD EDITOR", 23, 23, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, "Surukle: konum degistir  |  ESC: cikis", 118, 23, 0xFFB8B0C6);

        for (int i = 0; i < NAMES.length; i++) {
            if (!CannApiClient.isHudEnabled(i)) continue;
            int x = CannApiClient.getHudX(i, width);
            int y = CannApiClient.getHudY(i, height);
            int w = previewWidth(i);
            int h = previewHeight(i);
            boolean selected = dragging == i;
            c.fill(x - 2, y - 2, x + w + 2, y + h + 2, selected ? 0xFFFFFFFF : 0xFF625875);
            c.fill(x, y, x + w, y + h, 0xE51A1722);
            c.fill(x, y, x + w, y + 2, CannApiClient.accent);
            c.drawTextWithShadow(textRenderer, NAMES[i], x + 7, y + 7, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, "CannAPI", x + 7, y + 19, 0xFFB7A5D5);
        }

        c.drawTextWithShadow(textRenderer, "Not: HUD kutularini ekranda istedigin yere birak. Konumlar otomatik kaydedilir.",
                18, height - 22, 0xFFD0C9DA);
        super.render(c, mouseX, mouseY, delta);
    }

    private int previewWidth(int id) {
        return switch (id) {
            case 1 -> 142;
            case 2 -> 112;
            case 3 -> 78;
            case 4 -> 82;
            case 5 -> 104;
            case 6 -> 142;
            default -> 82;
        };
    }

    private int previewHeight(int id) {
        return switch (id) {
            case 3 -> 78;
            case 4 -> 22;
            case 5 -> 25;
            case 6 -> 54;
            default -> 25;
        };
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = NAMES.length - 1; i >= 0; i--) {
                if (!CannApiClient.isHudEnabled(i)) continue;
                int x = CannApiClient.getHudX(i, width);
                int y = CannApiClient.getHudY(i, height);
                int w = previewWidth(i);
                int h = previewHeight(i);
                if (mouseX >= x - 2 && mouseX <= x + w + 2 && mouseY >= y - 2 && mouseY <= y + h + 2) {
                    dragging = i;
                    dragOffsetX = (int) mouseX - x;
                    dragOffsetY = (int) mouseY - y;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging >= 0 && button == 0) {
            int x = Math.max(0, Math.min(width - previewWidth(dragging), (int) mouseX - dragOffsetX));
            int y = Math.max(48, Math.min(height - previewHeight(dragging) - 28, (int) mouseY - dragOffsetY));
            CannApiClient.setHudPosition(dragging, x, y);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging >= 0) {
            dragging = -1;
            CannApiClient.saveSettings();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}