package me.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import org.lwjgl.glfw.GLFW;

public class Visuals implements ClientModInitializer {
    static final String[] NAMES = {"Ночное зрение", "Буст FPS", "Шейдеры рук",
            "Кастомное небо", "Частицы", "Обводка блока", "Кастомный прицел"};
    static final String[] SUBS = {"подсветка в темноте", "прирост производительности", "скоро",
            "скоро", "эффекты частиц", "свой цвет вайрфрейма", "круг / квадрат"};
    static final String[] ICONS = {"☽", "⚡", "✋", "☁", "✦", "⬡", "◎"};
    static final boolean[] on = new boolean[7];
    static int cross, oldDistance, oldFov;
    static boolean nightApplied, zooming, oldShadows;
    static CloudRenderMode oldClouds;

    @Override
    public void onInitializeClient() {
        KeyBinding open = key("Меню", GLFW.GLFW_KEY_RIGHT_SHIFT);
        KeyBinding zoom = key("Zoom", GLFW.GLFW_KEY_C);

        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            ctx.drawTextWithShadow(mc.textRenderer, "TroAde visual | FPS: " + mc.getCurrentFps(), 6, 6, 0xFFB57BFF);
            int x = ctx.getScaledWindowWidth() / 2;
            int y = ctx.getScaledWindowHeight() / 2;
            if (cross == 1) {
                for (int a = 0; a < 360; a += 10) {
                    int px = x + (int) Math.round(Math.cos(Math.toRadians(a)) * 8);
                    int py = y + (int) Math.round(Math.sin(Math.toRadians(a)) * 8);
                    ctx.fill(px, py, px + 1, py + 1, 0xFFB57BFF);
                }
            } else if (cross == 2) {
                ctx.drawBorder(x - 7, y - 7, 15, 15, 0xFFB57BFF);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new Menu());

            if (zoom.isPressed() && !zooming) {
                oldFov = mc.options.getFov().getValue();
                mc.options.getFov().setValue(30);
                zooming = true;
            } else if (!zoom.isPressed() && zooming) {
                mc.options.getFov().setValue(oldFov);
                zooming = false;
            }

            if (mc.player == null || mc.world == null || mc.isPaused()) return;
            if (on[0]) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                nightApplied = true;
            } else if (nightApplied) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                nightApplied = false;
            }
            double dx = mc.player.getX() - mc.player.prevX;
            double dz = mc.player.getZ() - mc.player.prevZ;
            if (on[4] && dx * dx + dz * dz > 0.001) {
                mc.world.addParticle(ParticleTypes.END_ROD,
                        mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ(), 0, 0.01, 0);
            }
        });

        WorldRenderEvents.BLOCK_OUTLINE.register((context, outline) -> {
            if (!on[5]) return true;
            BlockPos pos = outline.blockPos();
            VoxelShape shape = outline.blockState().getOutlineShape(context.world(), pos);
            if (shape.isEmpty()) return true;
            Box b = shape.getBoundingBox().offset(pos.getX() - outline.cameraX(),
                    pos.getY() - outline.cameraY(), pos.getZ() - outline.cameraZ());
            VertexRendering.drawBox(context.matrixStack(),
                    context.consumers().getBuffer(RenderLayer.getLines()),
                    b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, 0.7f, 0.4f, 1f, 1f);
            return false;
        });
    }

    static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(name, InputUtil.Type.KEYSYM, code, "Troade Visual"));
    }

    static void toggle(int i) {
        if (i == 2 || i == 3) return;
        if (i == 6) {
            cross = (cross + 1) % 3;
            on[6] = cross != 0;
            return;
        }
        on[i] = !on[i];
        if (i != 1) return;
        var o = MinecraftClient.getInstance().options;
        if (on[1]) {
            oldClouds = o.getCloudRenderMode().getValue();
            oldShadows = o.getEntityShadows().getValue();
            oldDistance = o.getViewDistance().getValue();
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getEntityShadows().setValue(false);
            o.getViewDistance().setValue(6);
        } else {
            o.getCloudRenderMode().setValue(oldClouds);
            o.getEntityShadows().setValue(oldShadows);
            o.getViewDistance().setValue(oldDistance);
        }
    }

    static class Menu extends Screen {
        static final int W = 420, H = 650;

        Menu() {
            super(Text.literal("TroAde visual"));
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
            text(c, "ClickGUI · вкладка Visuals", 74, 55, 1f, 0xFF8A78AA);
            round(c, 340, 22, 12, 12, 6, 0xFF6FE08A);
            round(c, 362, 22, 12, 12, 6, 0xFFF5C451);
            round(c, 384, 22, 12, 12, 6, 0xFFF25F5C);
            c.fill(20, 76, W - 20, 77, 0xFF3D2A60);
            text(c, "ОПЦИИ", 24, 86, 1.1f, 0xFFB99BE6);

            int active = 0;
            for (int i = 0; i < 7; i++) {
                int y = 104 + i * 72;
                if (on[i]) active++;
                round(c, 20, y, W - 40, 64, 10, 0xFF7A55C0);
                round(c, 21, y + 1, W - 42, 62, 9, on[i] ? 0xFF38245A : 0xFF1C1132);
                text(c, ICONS[i], 34, y + 24, 2f, on[i] ? 0xFFC9A0FF : 0xFF7E6C9E);
                text(c, NAMES[i], 72, y + 16, 1.6f, on[i] ? 0xFFF0E6FF : 0xFFB0A0C8);
                text(c, SUBS[i], 72, y + 39, 1f, 0xFF7E6C9E);
                round(c, 340, y + 22, 42, 20, 10, on[i] ? 0xFFA45CF5 : 0xFF443362);
                round(c, on[i] ? 364 : 342, y + 24, 16, 16, 8, on[i] ? 0xFFFFFFFF : 0xFF8874A8);
            }
            text(c, "Активно: " + active + " · 7 модулей", 24, H - 26, 1.1f, 0xFFB99BE6);
            text(c, "v1.3", W - 50, H - 26, 1.1f, 0xFF8A78AA);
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
            for (int i = 0; i < 7; i++) {
                int row = 104 + i * 72;
                if (x >= 20 && x <= W - 20 && y >= row && y <= row + 64) {
                    toggle(i);
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }
}
