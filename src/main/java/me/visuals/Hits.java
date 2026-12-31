package me.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;

public class Hits implements ClientModInitializer {
    static boolean wasSwinging;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.world == null) return;
            boolean swinging = mc.player.handSwinging;
            if (swinging && !wasSwinging && mc.targetedEntity instanceof LivingEntity e) {
                Pvp.target = e;
                Pvp.hitTime = System.currentTimeMillis();
                if (Pvp.on[0]) {
                    for (int i = 0; i < 25; i++) {
                        mc.world.addParticle(ParticleTypes.WITCH, e.getParticleX(0.8), e.getRandomBodyY(),
                                e.getParticleZ(0.8), 0, 0.1, 0);
                    }
                }
                if (Pvp.on[1]) {
                    mc.getSoundManager().play(PositionedSoundInstance.master(
                            SoundEvents.BLOCK_BUBBLE_COLUMN_BUBBLE_POP, 1.2f));
                }
            }
            wasSwinging = swinging;
        });
    }
}
