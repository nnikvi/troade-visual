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
                double x = wrap(rnd.nextDouble() * 32 + Math.sin(t + i) * 0.4 - cam.x);
                double y = wrap(rnd.nextDouble() * 32 - t * (0.6 + rnd.nextDouble() * 0.6) - cam.y);
                double z = wrap(rnd.nextDouble() * 32 + Math.cos(t + i) * 0.4 - cam.z);
                for (int k = 0; k < 3; k++) {
                    double a = k * Math.PI / 3 + t * 0.5;
                    float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
                    Vector3f along = new Vector3f(r).mul(cos * 0.09f).add(new Vector3f(u).mul(sin * 0.09f));
                    Vector3f side = new Vector3f(r).mul(-sin * 0.012f).add(new Vector3f(u).mul(cos * 0.012f));
                    float[][] q = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
                    for (float[] p : q) {
                        buf.vertex(m, (float) x + along.x * p[0] + side.x * p[1],
                                (float) y + along.y * p[0] + side.y * p[1],
                                (float) z + along.z * p[0] + side.z * p[1]).color(0xDDB366FF);
                    }
                }
            }
        });
    }

    static double wrap(double v) {
        return ((v % 32) + 32) % 32 - 16;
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
            double f = 1 - Math.pow(Math.abs(dy) / 148.0, 2.0 / 3);
            int half = (int) (148 * Math.pow(Math.max(0, f), 1.5));
            rect(336 - half, cy + dy, 336 + half, cy + dy + 2, 0x6F00E0);
        }

        if (t > 1.2f) {
            line(512, 320, 584, 320, 14);
            line(548, 320, 548, 396, 14);
        }
        if (t > 1.5f) {
            line(612, 396, 612, 360, 14);
            arc(636, 360, 24, 180, 300, 14);
        }
        if (t > 1.8f) arc(696, 368, 28, 0, 360, 14);
        if (t > 2.1f) {
            line(732, 396, 764, 316, 14);
            line(764, 316, 796, 396, 14);
        }
        if (t > 2.4f) {
            arc(840, 368, 28, 0, 360, 14);
            line(868, 316, 868, 396, 14);
        }
        if (t > 2.7f) {
            arc(920, 368, 28, 45, 360, 14);
            line(892, 368, 948, 368, 14);
        }
        if (t > 3.1f) {
            line(822, 422, 834, 444, 6);
            line(834, 444, 846, 422, 6);
            line(862, 422, 862, 444, 6);
            line(862, 412, 862, 413, 6);
            line(900, 422, 882, 422, 6);
            line(882, 422, 882, 432, 6);
            line(882, 432, 900, 434, 6);
            line(900, 434, 900, 444, 6);
            line(900, 444, 882, 444, 6);
            line(916, 422, 916, 444, 6);
            line(916, 444, 938, 444, 6);
            line(938, 444, 938, 422, 6);
            arc(964, 433, 11, 0, 360, 6);
            line(976, 422, 976, 444, 6);
            line(992, 412, 992, 444, 6);
        }
        if (t > 3.8f) {
            line(792, 484, 1016, 484, 8);
            line(1016, 484, 1016, 540, 8);
            line(1016, 540, 792, 540, 8);
            line(792, 540, 792, 484, 8);
            int x = 820 + (int) (168 * Math.min(1, (t - 3.8f) / 1.3f));
