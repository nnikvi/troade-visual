package me.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Fx implements ClientModInitializer {
    static long start;
    static boolean done;
    static DrawContext c;
    static float alpha;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen)
                ScreenEvents.afterRender(screen).register((s, ctx, mx, my, d) -> intro(ctx));
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!Visuals.on[4] || context.consumers() == null) return;
            Vec3d cam = context.camera().getPos();
            Vector3f r = new Vector3f(1, 0, 0).rotate(context.camera().getRotation());
            Vector3f u = new Vector3f(0, 1, 0).rotate(context.camera().getRotation());
            VertexConsumer buf = context.consumers().getBuffer(RenderLayer.getDebugQuads());
            Matrix4f m = context.matrixStack().peek().getPositionMatrix();
            double t = (System.currentTimeMillis() % 10000000) / 1000.0;
            java.util.Random rnd = new java.util.Random(7);
            for (int i = 0; i < 350; i++) {
                float x = wrap(rnd.nextDouble() * 32 + Math.sin(t + i) * 0.4 - cam.x);
                float y = wrap(rnd.nextDouble() * 32 - t * 0.8 - cam.y);
                float z = wrap(rnd.nextDouble() * 32 + Math.cos(t + i) * 0.4 - cam.z);
                for (int k = 0; k < 3; k++) {
                    double a = k * Math.PI / 3 + t * 0.5;
                    float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
                    Vector3f l = new Vector3f(r).mul(cos * 0.09f).add(new Vector3f(u).mul(sin * 0.09f));
                    Vector3f s = new Vector3f(r).mul(-sin * 0.012f).add(new Vector3f(u).mul(cos * 0.012f));
                    buf.vertex(m, x - l.x - s.x, y - l.y - s.y, z - l.z - s.z).color(0xDDB366FF);
                    buf.vertex(m, x + l.x - s.x, y + l.y - s.y, z + l.z - s.z).color(0xDDB366FF);
                    buf.vertex(m, x + l.x + s.x, y + l.y + s.y, z + l.z + s.z).color(0xDDB366FF);
                    buf.vertex(m, x - l.x + s.x, y - l.y + s.y, z - l.z + s.z).color(0xDDB366FF);
                }
            }
        });
    }

    static float wrap(double v) {
        return (float) (((v % 32) + 32) % 32 - 16);
    }

    public static void intro(DrawContext ctx) {
        if (done) return;
        if (start == 0) start = System.currentTimeMillis();
        float t = (System.currentTimeMillis() - start) / 1000f;
        if (t > 5.7f) {
            done = true;
            return;
        }
        c = ctx;
        alpha = t < 5.2f ? 1 : Math.max(0, (5.7f - t) * 2);
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 1000);
        rect(0, 0, w, h, 0x29005E);
        float s = Math.min(w / 1100f, h / 720f);
        ctx.getMatrices().translate(w / 2f - 590 * s, h / 2f - 360 * s, 0);
        ctx.getMatrices().scale(s, s, 1);

        float rise = Math.max(0, 1 - t / 1.2f);
        int cy = 360 + (int) (400 * rise * rise);
        for (int dy = -148; dy < 148; dy += 2) {
            double f = Math.max(0, 1 - Math.pow(Math.abs(dy) / 148.0, 2.0 / 3));
            int half = (int) (148 * Math.pow(f, 1.5));
            rect(336 - half, cy + dy, 336 + half, cy + dy + 2, 0x6F00E0);
        }

        if (t > 1.2f) path(14, 512,320, 584,320);
        if (t > 1.2f) path(14, 548,320, 548,396);
        if (t > 1.5f) path(14, 612,396, 612,360, 624,340, 648,340);
        if (t > 1.8f) path(14, 682,340, 710,340, 724,354, 724,382, 710,396, 682,396, 668,382, 668,354, 682,340);
        if (t > 2.1f) path(14, 732,396, 764,316, 796,396);
        if (t > 2.4f) path(14, 868,316, 868,396, 826,396, 812,382, 812,354, 826,340, 868,340);
        if (t > 2.7f) path(14, 892,368, 948,368, 934,340, 906,340, 892,354, 892,382, 906,396, 940,396);
        if (t > 3.1f) {
            path(6, 822,422, 834,444, 846,422);
            path(6, 862,422, 862,444);
            path(6, 862,412, 862,413);
            path(6, 900,422, 882,422, 882,432, 900,434, 900,444, 882,444);
            path(6, 916,422, 916,444, 938,444, 938,422);
            path(6, 954,422, 976,422, 976,444, 954,444, 954,434, 976,434);
            path(6, 992,412, 992,444);
        }
        if (t > 3.8f) {
            path(8, 792,484, 1016,484, 1016,540, 792,540, 792,484);
            int x = 820 + (int) (168 * Math.min(1, (t - 3.8f) / 1.3f));
            rect(x - 16, 496, x + 16, 528, 0xFFFFFF);
        }
        ctx.getMatrices().pop();
    }

    static void rect(int x1, int y1, int x2, int y2, int rgb) {
        c.fill(RenderLayer.getGuiOverlay(), x1, y1, x2, y2, ((int) (255 * alpha) << 24) | rgb);
    }

    static void path(int size, int... p) {
        for (int k = 0; k + 3 < p.length; k += 2) {
            int steps = (int) (Math.hypot(p[k + 2] - p[k], p[k + 3] - p[k + 1]) / 2) + 1;
            for (int i = 0; i <= steps; i++) {
                int x = p[k] + (p[k + 2] - p[k]) * i / steps - size / 2;
                int y = p[k + 1] + (p[k + 3] - p[k + 1]) * i / steps - size / 2;
                rect(x, y, x + size, y + size, 0xFFFFFF);
            }
        }
    }
}
