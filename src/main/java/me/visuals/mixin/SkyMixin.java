package me.visuals.mixin;

import me.visuals.SecondPage;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class SkyMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void sky(CallbackInfoReturnable<Integer> cir) {
        if (SecondPage.sky == 1) cir.setReturnValue(0xFF000000);
        if (SecondPage.sky == 2) cir.setReturnValue(0xFF4B1586);
    }
}
