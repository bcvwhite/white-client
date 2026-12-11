package com.whiteclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.whiteclient.WhiteConfig;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ScreenEffectRenderer.class)
public class LowFireMixin {
    @Redirect(
            method = "*",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"),
            require = 0
    )
    private static void onFireTranslate(PoseStack poseStack, float x, float y, float z) {
        if (WhiteConfig.lowFire && y < 0.0f) {
            poseStack.translate(x, y - 0.25f, z);
        } else {
            poseStack.translate(x, y, z);
        }
    }
}
