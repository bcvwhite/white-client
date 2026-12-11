package com.whiteclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;

public class WhiteClientMod implements ClientModInitializer {

    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();
    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.whiteclient.menu",
                InputConstants.KEY_RSHIFT,
                KeyMapping.Category.MISC
        ), KeyMappingContext.IN_GAME);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                openMenu(client);
            }
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("whiteclient", "hud"),
                HudRenderer::render
        );
    }

    private static void openMenu(Minecraft client) {
        try {
            for (Field f : Minecraft.class.getDeclaredFields()) {
                if (f.getType() == Screen.class) {
                    f.setAccessible(true);
                    if (f.get(client) != null) return;
                    break;
                }
            }
            for (Method m : Minecraft.class.getMethods()) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == Screen.class) {
                    m.invoke(client, new WhiteGuiScreen());
                    return;
                }
            }
        } catch (Exception ignored) {
        }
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
