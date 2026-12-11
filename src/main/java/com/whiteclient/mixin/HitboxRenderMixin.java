package com.whiteclient.mixin;

import com.whiteclient.WhiteConfig;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityRenderDispatcher.class)
public class HitboxRenderMixin {
    @ModifyVariable(method = "renderHitbox", at = @At("HEAD"), ordinal = 1, argsOnly = true, require = 0)
    private static float modifyRed(float red) {
        return WhiteConfig.customHitboxes ? 0.2f : red;
    }

    @ModifyVariable(method = "renderHitbox", at = @At("HEAD"), ordinal = 2, argsOnly = true, require = 0)
    private static float modifyGreen(float green) {
        return WhiteConfig.customHitboxes ? 0.9f : green;
    }

    @ModifyVariable(method = "renderHitbox", at = @At("HEAD"), ordinal = 3, argsOnly = true, require = 0)
    private static float modifyBlue(float blue) {
        return WhiteConfig.customHitboxes ? 1.0f : blue;
    }
}
