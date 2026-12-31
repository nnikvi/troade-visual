package me.visuals.mixin;

import me.visuals.Pvp;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class AnimMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void start(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                       ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers,
                       int light, CallbackInfo ci) {
        matrices.push();
        if (Pvp.on[4] && item.isOf(Items.SHIELD)) matrices.translate(0f, -0.25f, 0f);
        if (Pvp.on[3] && hand == Hand.MAIN_HAND && swing > 0) {
            float s = (float) Math.sin(swing * Math.PI);
            matrices.translate(0f, 0.1f * s, -0.15f * s);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-20f * s));
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void end(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                     ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers,
                     int light, CallbackInfo ci) {
        matrices.pop();
    }
}
