package com.whiteclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public class WhiteClientMod implements ClientModInitializer {

    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();
    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.whiteclient.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.whiteclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new WhiteGuiScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((graphics, tickCounter) -> HudRenderer.render(graphics));
    }

    public static void registerLeftClick() {
        leftClicks.addLast(System.currentTimeMillis());
    }

    public static void registerRightClick() {
        rightClicks.addLast(System.currentTimeMillis());
    }

    public static int getLeftCps() {
        long now = System.currentTimeMillis();
        while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000L) {
            leftClicks.removeFirst();
        }
        return leftClicks.size();
    }

    public static int getRightCps() {
        long now = System.currentTimeMillis();
        while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000L) {
            rightClicks.removeFirst();
        }
        return rightClicks.size();
    }
}
