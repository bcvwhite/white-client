package com.whiteclient.mixin;

import com.whiteclient.WhiteClientMod;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseClickMixin {
    @Inject(method = "onButton", at = @At("HEAD"), require = 0)
    private void onMouseButton(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (action == 1) { // 1 = нажатие кнопки (PRESS)
            if (info.button() == 0) {
                WhiteClientMod.registerLeftClick();
            } else if (info.button() == 1) {
                WhiteClientMod.registerRightClick();
            }
        }
    }
}
