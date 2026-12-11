package com.whiteclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public class HudRenderer {

    public static void render(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.options.hideGui) return;

        Font font = client.font;
        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();

        // 1. CPS и Пинг (верхний левый угол)
        int topY = 6;
        if (WhiteConfig.cpsHud) {
            String cpsText = "CPS: " + WhiteClientMod.getLeftCps() + " | " + WhiteClientMod.getRightCps();
            drawBadge(graphics, font, cpsText, 6, topY);
            topY += 16;
        }
        if (WhiteConfig.pingHud) {
            int ping = 0;
            if (client.getConnection() != null) {
                PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
                if (info != null) ping = info.getLatency();
            }
            drawBadge(graphics, font, "Ping: " + ping + " ms", 6, topY);
        }

        // 2. Прочность брони (справа от хотбара)
        if (WhiteConfig.armorHud) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int armorX = width / 2 + 98;
            int armorY = height - 70;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = client.player.getItemBySlot(slot);
                if (!stack.isEmpty() && stack.isDamageableItem()) {
                    int remaining = stack.getMaxDamage() - stack.getDamageValue();
                    int color = remaining < stack.getMaxDamage() * 0.25 ? 0xFFFF5555 : 0xFFFFFFFF;
                    graphics.renderItem(stack, armorX, armorY);
                    graphics.drawString(font, String.valueOf(remaining), armorX + 18, armorY + 4, color, true);
                    armorY += 16;
                }
            }
        }

        // 3. Расходники: тотемы, золотые яблоки, кристаллы (слева от хотбара)
        if (WhiteConfig.consumablesHud) {
            Item[] items = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.END_CRYSTAL};
            int itemX = width / 2 - 125;
            int itemY = height - 70;
            for (Item item : items) {
                int count = countItem(client.player, item);
                if (count > 0) {
                    ItemStack display = new ItemStack(item);
                    graphics.renderItem(display, itemX, itemY);
                    graphics.drawString(font, String.valueOf(count), itemX - font.width(String.valueOf(count)) - 2, itemY + 4, 0xFFFFFFFF, true);
                    itemY += 16;
                }
            }
        }

        // 4. Активные эффекты зелий (справа по центру экрана)
        if (WhiteConfig.potionHud) {
            int potY = height / 2 - 30;
            for (MobEffectInstance effect : client.player.getActiveEffects()) {
                String name = effect.getEffect().value().getDisplayName().getString();
                int sec = effect.getDuration() / 20;
                String time = String.format("%d:%02d", sec / 60, sec % 60);
                String text = name + " " + (effect.getAmplifier() + 1) + " (" + time + ")";
                int textW = font.width(text);
                drawBadge(graphics, font, text, width - textW - 12, potY);
                potY += 16;
            }
        }

        // 5. Target HUD (только для цели в прицеле)
        if (WhiteConfig.targetHud && client.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
            int boxW = 115;
            int boxH = 34;
            int boxX = width / 2 + 12;
            int boxY = height / 2 + 12;

            graphics.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0x90000000);
            graphics.drawString(font, target.getName().getString(), boxX + 5, boxY + 4, 0xFFFFFFFF, true);

            float hp = Math.max(0, target.getHealth());
            float maxHp = Math.max(1, target.getMaxHealth());
            float ratio = Math.min(1.0f, hp / maxHp);

            graphics.fill(boxX + 5, boxY + 16, boxX + boxW - 5, boxY + 22, 0xFF333333);
            graphics.fill(boxX + 5, boxY + 16, boxX + 5 + (int) ((boxW - 10) * ratio), boxY + 22, 0xFFFF4444);
            graphics.drawString(font, String.format("%.1f HP", hp), boxX + 5, boxY + 24, 0xFFDDDDDD, true);
        }
    }

    private static void drawBadge(GuiGraphics graphics, Font font, String text, int x, int y) {
        int w = font.width(text);
        graphics.fill(x - 2, y - 2, x + w + 4, y + 10, 0x80000000);
        graphics.drawString(font, text, x + 1, y, 0xFFFFFFFF, true);
    }

    private static int countItem(Player player, Item item) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) count += stack.getCount();
        }
        return count;
    }
}
