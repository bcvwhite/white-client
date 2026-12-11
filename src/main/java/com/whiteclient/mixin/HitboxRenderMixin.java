package com.whiteclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.whiteclient.WhiteConfig;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class HitboxRenderMixin {
    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true, require = 0)
    private static void onRenderHitbox(PoseStack matrices, VertexConsumer vertices, Entity entity, float tickDelta, float red, float green, float blue, CallbackInfo ci) {
        if (WhiteConfig.customHitboxes) {
            AABB box = entity.getBoundingBox().move(-entity.getX(), -entity.getY(), -entity.getZ());
            ShapeRenderer.renderLineBox(matrices, vertices, box, 0.2f, 0.9f, 1.0f, 1.0f);
            ci.cancel();
        }
    }
}
