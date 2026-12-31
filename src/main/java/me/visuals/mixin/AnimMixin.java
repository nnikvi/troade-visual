package me.visuals.mixin;

import me.visuals.Pvp;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class AnimMixin {
    private boolean troadePushed;

    @Shadow
    public abstract void renderItem(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
                                    boolean leftHanded, MatrixStack matrices,
                                    VertexConsumerProvider consumers, int light);

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void start(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                       ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers,
                       int light, CallbackInfo ci) {
        troadePushed = false;
        if (Pvp.on[3] && hand == Hand.MAIN_HAND && item.isIn(ItemTags.SWORDS)) {
            float s = (float) Math.sin(Math.sqrt(swing) * Math.PI);
            matrices.push();
            matrices.translate(0.6f, -0.28f - 0.12f * s - 0.4f * equip, -0.95f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(130f + 40f * s));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(15f));
            matrices.scale(0.75f, 0.75f, 0.75f);
            renderItem(player, item, ModelTransformationMode.NONE, false, matrices, consumers, light);
            matrices.pop();
            ci.cancel();
        } else if (Pvp.on[4] && item.isOf(Items.SHIELD)) {
            matrices.push();
            matrices.translate(0f, -0.25f, 0f);
            troadePushed = true;
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void end(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                     ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers,
                     int light, CallbackInfo ci) {
        if (troadePushed) {
            matrices.pop();
            troadePushed = false;
        }
    }
}
