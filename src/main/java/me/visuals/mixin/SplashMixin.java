package me.visuals.mixin;

import me.visuals.Fx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public class SplashMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void intro(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Fx.intro(context);
    }
}
