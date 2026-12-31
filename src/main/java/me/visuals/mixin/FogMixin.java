package me.visuals.mixin;

import me.visuals.SecondPage;
import net.minecraft.client.render.BackgroundRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"))
    private static void fog(CallbackInfoReturnable<Vector4f> cir) {
        if (SecondPage.sky == 1) cir.getReturnValue().set(0f, 0f, 0f, 1f);
        if (SecondPage.sky == 2) cir.getReturnValue().set(0.2f, 0.05f, 0.35f, 1f);
    }
}
