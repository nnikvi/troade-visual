package me.visuals;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

import java.awt.Color;

public class Extra implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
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
        Color c = Color.getHSBColor((System.currentTimeMillis() % 4000) / 4000f, 0.6f, 1f);
        RenderSystem.setShaderColor(c.getRed() / 255f, c.getGreen() / 255f, c.getBlue() / 255f, 1f);
    }

    public static void endHand() {
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }
}
