package me.visuals.mixin;

import me.visuals.Plus;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class LookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void look(double dx, double dy, CallbackInfo ci) {
        if (!Plus.free || (Object) this != MinecraftClient.getInstance().player) return;
        Plus.yaw += (float) dx * 0.15f;
        Plus.pitch = Math.max(-90f, Math.min(90f, Plus.pitch + (float) dy * 0.15f));
        ci.cancel();
    }
}
