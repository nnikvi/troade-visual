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
    static final String[] NAMES = {"Ночное зрение", "Буст FPS", "Шейдеры рук (скоро)",
            "Кастомное небо (скоро)", "Частицы", "Обводка блока"};
    static final boolean[] on = new boolean[6];
    static boolean nightApplied;
    static CloudRenderMode oldClouds;
    static boolean oldShadows;
    static int oldDistance;

    @Override
    public void onInitializeClient() {
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Troade Visual menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Troade Visual"));

        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            ctx.drawTextWithShadow(mc.textRenderer, "TroAde visual | FPS: " + mc.getCurrentFps(), 6, 6, 0xFFB57BFF);
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new Menu());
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
            Box box = shape.getBoundingBox().offset(
                    pos.getX() - outline.cameraX(),
                    pos.getY() - outline.cameraY(),
                    pos.getZ() - outline.cameraZ());
            VertexRendering.drawBox(context.matrixStack(),
                    context.consumers().getBuffer(RenderLayer.getLines()),
                    box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
                    0.7f, 0.4f, 1f, 1f);
            return false;
        });
    }

    static void toggle(int i) {
        if (i == 2 || i == 3) return;
        on[i] = !on[i];
        if (i != 1) return;
        var options = MinecraftClient.getInstance().options;
        if (on[1]) {
            oldClouds = options.getCloudRenderMode().getValue();
            oldShadows = options.getEntityShadows().getValue();
            oldDistance = options.getViewDistance().getValue();
            options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            options.getEntityShadows().setValue(false);
            options.getViewDistance().setValue(6);
        } else {
            options.getCloudRenderMode().setValue(oldClouds);
            options.getEntityShadows().setValue(oldShadows);
            options.getViewDistance().setValue(oldDistance);
        }
    }

    static class Menu extends Screen {
        Menu() {
            super(Text.literal("TroAde visual"));
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            super.render(ctx, mouseX, mouseY, delta);
            int x = width / 2 - 100;
            int y = height / 2 - 90;
            ctx.fill(x - 8, y - 8, x + 208, y + 178, 0xF01A1030);
            ctx.drawTextWithShadow(textRenderer, "TroAde visual", x, y, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, "v1.2", x + 180, y, 0xFF8A6BC0);
            for (int i = 0; i < 6; i++) {
                int row = y + 18 + i * 25;
                ctx.fill(x, row, x + 200, row + 22, on[i] ? 0xFF3D2860 : 0xFF241740);
                ctx.drawTextWithShadow(textRenderer, NAMES[i], x + 8, row + 7, 0xFFE8DCFF);
                ctx.fill(x + 168, row + 6, x + 192, row + 16, on[i] ? 0xFFA45CFF : 0xFF4A3A66);
                int knob = on[i] ? x + 182 : x + 170;
                ctx.fill(knob, row + 7, knob + 8, row + 15, 0xFFFFFFFF);
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int x = width / 2 - 100;
            int y = height / 2 - 90;
            for (int i = 0; i < 6; i++) {
                int row = y + 18 + i * 25;
                if (mouseX >= x && mouseX <= x + 200 && mouseY >= row && mouseY <= row + 22) {
                    toggle(i);
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }
}
