package me.visuals.mixin;

import me.visuals.Extra;
import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    private static final String TARGET = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V";

    @Inject(method = TARGET, at = @At("HEAD"))
    private void start(CallbackInfo ci) {
        Extra.startHand();
    }

    @Inject(method = TARGET, at = @At("TAIL"))
    private void end(CallbackInfo ci) {
        Extra.endHand();
    }
}
