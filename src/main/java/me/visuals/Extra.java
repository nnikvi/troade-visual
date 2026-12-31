package me.visuals;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.Arm;
import org.joml.Matrix4f;

public class Extra implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!Visuals.on[2] || mc.options.hudHidden || !mc.options.getPerspective().isFirstPerson()) return;
            int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
            boolean right = mc.options.getMainArm().getValue() == Arm.RIGHT;
            int cx = (int) (w * (right ? 0.76f : 0.24f)), cy = (int) (h * 0.82f);
            for (int wave = 0; wave < 3; wave++) {
                float p = ((System.currentTimeMillis() % 1800) / 1800f + wave / 3f) % 1f;
                float radius = 8 + p * h * 0.3f;
                for (int layer = 0; layer < 4; layer++) {
                    int alpha = (int) ((1 - p) * (150 - layer * 35));
                    float r = radius - layer * 1.5f;
                    for (int i = 0; i < 120; i++) {
                        double a = i * Math.PI / 60;
                        int x = cx + (int) (Math.cos(a) * r);
                        int y = cy + (int) (Math.sin(a) * r);
                        ctx.fill(x - 1, y - 1, x + 1, y + 1, (alpha << 24) | 0xA855F7);
                    }
                }
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!Visuals.on[3] || context.consumers() == null) return;
            VertexConsumer buf = context.consumers().getBuffer(RenderLayer.getDebugQuads());
            Matrix4f m = context.matrixStack().peek().getPositionMatrix();
            float t = (System.currentTimeMillis() % 1000000) / 1500f;
            int[] colors = {0x33FF99, 0x33CCFF, 0xAA55FF};
            for (int band = 0; band < 3; band++) {
                for (int i = 0; i < 60; i++) {
                    float a = (float) (i * Math.PI / 30);
                    float b = (float) ((i + 1) * Math.PI / 30);
                    float r = 70 + band * 8;
                    float y1 = 30 + band * 7 + (float) Math.sin(a * 3 + t + band) * 6;
                    float y2 = 30 + band * 7 + (float) Math.sin(b * 3 + t + band) * 6;
                    int c = colors[band];
                    float x1 = (float) Math.cos(a) * r, z1 = (float) Math.sin(a) * r;
                    float x2 = (float) Math.cos(b) * r, z2 = (float) Math.sin(b) * r;
                    buf.vertex(m, x1, y1, z1).color(0x70000000 | c);
                    buf.vertex(m, x2, y2, z2).color(0x70000000 | c);
                    buf.vertex(m, x2, y2 + 16, z2).color(c);
                    buf.vertex(m, x1, y1 + 16, z1).color(c);
                }
            }
        });
    }

    public static void startHand() {
        if (!Visuals.on[2]) return;
        float p = 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() / 286.0);
        RenderSystem.setShaderColor(1f + 0.4f * p, 0.35f, 1.5f + 0.5f * p, 1f);
    }

    public static void endHand() {
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }
}
