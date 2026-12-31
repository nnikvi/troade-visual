package me.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class Plus implements ClientModInitializer {
    public static boolean free;
    public static float yaw, pitch;
    static Perspective old;
    static boolean wasGround;
    static Vec3d jump;
    static long jumpTime;

    @Override
    public void onInitializeClient() {
        KeyBinding look = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Free look", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "Troade Visual"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            if (look.isPressed() && !free) {
                old = mc.options.getPerspective();
                yaw = mc.player.getYaw();
                pitch = mc.player.getPitch();
                mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
                free = true;
            } else if (!look.isPressed() && free) {
                mc.options.setPerspective(old);
                free = false;
            }
            if (wasGround && !mc.player.isOnGround() && mc.player.getVelocity().y > 0) {
                jump = mc.player.getPos();
                jumpTime = System.currentTimeMillis();
            }
            wasGround = mc.player.isOnGround();
        });

        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden || !(mc.targetedEntity instanceof LivingEntity e)) return;
            int x = ctx.getScaledWindowWidth() / 2 + 15;
            int y = ctx.getScaledWindowHeight() / 2 + 10;
            ctx.fill(x, y, x + 110, y + 30, 0xC01A1030);
            ctx.drawTextWithShadow(mc.textRenderer, e.getName().getString(), x + 5, y + 5, 0xFFFFFFFF);
            int bar = (int) (100 * Math.min(1f, e.getHealth() / e.getMaxHealth()));
            ctx.fill(x + 5, y + 19, x + 105, y + 24, 0xFF443362);
            ctx.fill(x + 5, y + 19, x + 5 + bar, y + 24, 0xFFA45CF5);
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            float age = (System.currentTimeMillis() - jumpTime) / 700f;
            if (jump == null || age > 1 || context.consumers() == null) return;
            Vec3d c = jump.subtract(context.camera().getPos());
            VertexConsumer buf = context.consumers().getBuffer(RenderLayer.getDebugQuads());
            Matrix4f m = context.matrixStack().peek().getPositionMatrix();
            int color = ((int) (220 * (1 - age)) << 24) | 0xA45CF5;
            float r = 0.3f + age * 1.2f, y = (float) c.y + 0.05f;
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI / 20, b = (i + 1) * Math.PI / 20;
                float[][] v = {
                        {(float) Math.cos(a) * r, (float) Math.sin(a) * r},
                        {(float) Math.cos(a) * (r + 0.1f), (float) Math.sin(a) * (r + 0.1f)},
                        {(float) Math.cos(b) * (r + 0.1f), (float) Math.sin(b) * (r + 0.1f)},
                        {(float) Math.cos(b) * r, (float) Math.sin(b) * r}};
                for (float[] p : v) buf.vertex(m, (float) c.x + p[0], y, (float) c.z + p[1]).color(color);
            }
        });
    }
}
