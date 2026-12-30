package me.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class Visuals implements ClientModInitializer {
    static boolean hud = true;
    static boolean trail = true;

    @Override
    public void onInitializeClient() {
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Troade Visual menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Troade Visual"));

        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!hud || mc.player == null || mc.options.hudHidden) return;
            ctx.drawTextWithShadow(mc.textRenderer, "Troade Visual | FPS: " + mc.getCurrentFps(), 6, 6, 0xFF55FFFF);
            String pos = String.format("XYZ: %.0f %.0f %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            ctx.drawTextWithShadow(mc.textRenderer, pos, 6, 18, 0xFFFFFFFF);
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new Menu());
            if (!trail || mc.player == null || mc.world == null || mc.isPaused()) return;
            double dx = mc.player.getX() - mc.player.prevX;
            double dz = mc.player.getZ() - mc.player.prevZ;
            if (dx * dx + dz * dz > 0.001) {
                mc.world.addParticle(ParticleTypes.END_ROD,
                        mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ(), 0, 0.01, 0);
            }
        });
    }

    static class Menu extends Screen {
        Menu() {
            super(Text.literal("Troade Visual"));
        }

        @Override
        protected void init() {
            add(0, "HUD вкл/выкл", () -> hud = !hud);
            add(1, "След вкл/выкл", () -> trail = !trail);
            add(2, "Буст FPS", () -> {
                client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
                client.options.getEntityShadows().setValue(false);
                client.options.getViewDistance().setValue(6);
                client.options.getEnableVsync().setValue(false);
                client.options.write();
            });
        }

        private void add(int row, String name, Runnable action) {
            addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> action.run())
                    .dimensions(width / 2 - 75, 40 + row * 24, 150, 20)
                    .build());
        }
    }
}
