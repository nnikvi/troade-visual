package me.visuals.mixin;

import me.visuals.Pvp;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class FireMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void start(MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        matrices.push();
        if (Pvp.on[4]) matrices.translate(0f, -0.3f, 0f);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void end(MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        matrices.pop();
    }
}
