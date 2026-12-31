package me.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class Pvp implements ClientModInitializer {
    public static final boolean[] on = new boolean[5];
    static LivingEntity target;
    static long hitTime;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof SecondPage) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Стр. 3 →"),
                        b -> client.setScreen(new Page())).dimensions(5, 5, 60, 20).build());
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (world.isClient && player == mc.player && entity instanceof LivingEntity e) {
                target = e;
                hitTime = System.currentTimeMillis();
                if (on[0]) mc.particleManager.addEmitter(e, ParticleTypes.WITCH);
                if (on[1]) player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6f, 1.7f);
            }
            return ActionResult.PASS;
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!on[2] || context.consumers() == null || target == null || !target.isAlive()
                    || System.currentTimeMillis() - hitTime > 5000) return;
            Vec3d c = target.getPos().subtract(context.camera().getPos());
            VertexConsumer buf = context.consumers().getBuffer(RenderLayer.getDebugQuads());
            Matrix4f m = context.matrixStack().peek().getPositionMatrix();
            double t = System.currentTimeMillis() / 300.0;
            float y = (float) (c.y + target.getHeight() * (0.5 + 0.5 * Math.sin(t)));
            float r = target.getWidth() + 0.2f;
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI / 20, b = (i + 1) * Math.PI / 20;
                float x1 = (float) (c.x + Math.cos(a) * r), z1 = (float) (c.z + Math.sin(a) * r);
                float x2 = (float) (c.x + Math.cos(b) * r), z2 = (float) (c.z + Math.sin(b) * r);
                buf.vertex(m, x1, y, z1).color(0xEEA855F7);
                buf.vertex(m, x2, y, z2).color(0xEEA855F7);
                buf.vertex(m, x2, y + 0.12f, z2).color(0x22A855F7);
                buf.vertex(m, x1, y + 0.12f, z1).color(0x22A855F7);
            }
        });
    }

    static class Page extends Screen {
        static final int W = 420, H = 650;
        static final String[] NAMES = {"Частицы удара", "Звук удара", "Target ESP",
                "Анимация удара", "Низкий огонь и щит", "← Назад"};

        Page() {
            super(Text.literal("TroAde visual 3"));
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
            text(c, "✦ TroAde visual", 24, 24, 2.3f, 0xFFF0E6FF);
            text(c, "ClickGUI · страница 3 · PvP", 26, 55, 1f, 0xFF8A78AA);
            c.fill(20, 76, W - 20, 77, 0xFF3D2A60);
            for (int i = 0; i < 6; i++) {
                int y = 104 + i * 72;
                boolean active = i < 5 && on[i];
                round(c, 20, y, W - 40, 64, 10, 0xFF7A55C0);
                round(c, 21, y + 1, W - 42, 62, 9, active ? 0xFF38245A : 0xFF1C1132);
                text(c, NAMES[i], 40, y + 24, 1.6f, 0xFFF0E6FF);
                if (i < 5) {
                    round(c, 340, y + 22, 42, 20, 10, active ? 0xFFA45CF5 : 0xFF443362);
                    round(c, active ? 364 : 342, y + 24, 16, 16, 8, 0xFFFFFFFF);
                }
            }
            c.getMatrices().pop();
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            float s = scale();
            double x = (mouseX - (width - W * s) / 2) / s;
            double y = (mouseY - (height - H * s) / 2) / s;
            for (int i = 0; i < 6; i++) {
                int row = 104 + i * 72;
                if (x >= 20 && x <= W - 20 && y >= row && y <= row + 64) {
                    if (i < 5) on[i] = !on[i];
                    else client.setScreen(new SecondPage());
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }
}
