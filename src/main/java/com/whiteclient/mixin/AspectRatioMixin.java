package com.whiteclient.mixin;

import com.whiteclient.WhiteConfig;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class AspectRatioMixin {
    @Inject(method = "getProjectionMatrix*", at = @At("RETURN"), cancellable = true, require = 0)
    private void onGetProjectionMatrix(CallbackInfoReturnable<Matrix4f> cir) {
        if (WhiteConfig.aspectRatio && WhiteConfig.aspectRatioValue != 1.0f) {
            Matrix4f matrix = new Matrix4f(cir.getReturnValue());
            matrix.scale(WhiteConfig.aspectRatioValue, 1.0f, 1.0f);
            cir.setReturnValue(matrix);
        }
    }
}
