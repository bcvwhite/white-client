package com.whiteclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.whiteclient.WhiteConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class LowFireMixin {
    @Inject(method = "renderFire", at = @At("HEAD"))
    private static void onRenderFire(Minecraft client, PoseStack matrices, CallbackInfo ci) {
        if (WhiteConfig.lowFire) {
            matrices.translate(0.0, -0.3, 0.0);
        }
    }
}
