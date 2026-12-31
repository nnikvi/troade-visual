package me.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SecondPage extends Screen {
    static final int W = 420, H = 650;
    public static int sky;

    public SecondPage() {
        super(Text.literal("TroAde visual 2"));
    }

    float scale() {
        return Math.min((height - 10f) / H, (width - 10f) / W);
    }

    void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        for (int i = 0; i < r; i++) {
            int in = r - (int) Math.sqrt(r * r - (r - i) * (r - i));
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            c.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    void text(DrawContext c, String s, int x, int y, float size, int color) {
        c.getMatrices().push();
        c.getMatrices().translate(x, y, 0);
        c.getMatrices().scale(size, size, 1);
        c.drawText(textRenderer, s, 0, 0, color, false);
        c.getMatrices().pop();
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        float s = scale();
        c.getMatrices().push();
        c.getMatrices().translate((width - W * s) / 2, (height - H * s) / 2, 0);
        c.getMatrices().scale(s, s, 1);
        round(c, 0, 0, W, H, 18, 0xFF4B3F8F);
        round(c, 2, 2, W - 4, H - 4, 16, 0xFF1A1030);
        round(c, 20, 18, 44, 44, 10, 0xFF9B5CE0);
        round(c, 22, 20, 40, 40, 9, 0xFF140A24);
        text(c, "✦", 34, 31, 2.5f, 0xFFB57BFF);
        text(c, "TroAde visual", 74, 24, 2.3f, 0xFFF0E6FF);
        c.fill(74, 48, 240, 49, 0xFF6A78C8);
        text(c, "ClickGUI · страница 2", 74, 55, 1f, 0xFF8A78AA);
        round(c, 340, 22, 12, 12, 6, 0xFF6FE08A);
        round(c, 362, 22, 12, 12, 6, 0xFFF5C451);
        round(c, 384, 22, 12, 12, 6, 0xFFF25F5C);
        c.fill(20, 76, W - 20, 77, 0xFF3D2A60);
        text(c, "ОПЦИИ", 24, 86, 1.1f, 0xFFB99BE6);

        String[] skyNames = {"обычное", "чёрное", "фиолетовое"};
        String[] names = {"Free look", "Target HUD", "Круги при прыжке", "Небо: " + skyNames[sky], "← Назад"};
        String[] subs = {"держать V", "здоровье цели", "фиолетовое кольцо", "нажми, чтобы сменить", "страница 1"};
        boolean[] on = {Plus.lookOn, Plus.hudOn, Plus.ringOn, sky != 0, false};
        for (int i = 0; i < 5; i++) {
            int y = 104 + i * 72;
            round(c, 20, y, W - 40, 64, 10, 0xFF7A55C0);
            round(c, 21, y + 1, W - 42, 62, 9, on[i] ? 0xFF38245A : 0xFF1C1132);
            text(c, names[i], 40, y + 16, 1.6f, 0xFFF0E6FF);
            text(c, subs[i], 40, y + 39, 1f, 0xFF7E6C9E);
            if (i < 4) {
                round(c, 340, y + 22, 42, 20, 10, on[i] ? 0xFFA45CF5 : 0xFF443362);
                round(c, on[i] ? 364 : 342, y + 24, 16, 16, 8, on[i] ? 0xFFFFFFFF : 0xFF8874A8);
            }
        }
        c.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float s = scale();
        double x = (mouseX - (width - W * s) / 2) / s;
        double y = (mouseY - (height - H * s) / 2) / s;
        if (x >= 380 && x <= 400 && y >= 18 && y <= 38) {
            close();
            return true;
        }
        for (int i = 0; i < 5; i++) {
            int row = 104 + i * 72;
            if (x >= 20 && x <= W - 20 && y >= row && y <= row + 64) {
                if (i == 0) Plus.lookOn = !Plus.lookOn;
                if (i == 1) Plus.hudOn = !Plus.hudOn;
                if (i == 2) Plus.ringOn = !Plus.ringOn;
                if (i == 3) sky = (sky + 1) % 3;
                if (i == 4) client.setScreen(new Visuals.Menu());
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
