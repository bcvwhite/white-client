package com.whiteclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class WhiteGuiScreen extends Screen {

    public WhiteGuiScreen() {
        super(Component.literal("White Client — Настройки"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 95;
        int leftCol = centerX - 155;
        int rightCol = centerX + 5;

        // Левая колонка: Визуалы
        addToggle(leftCol, startY, "Low Fire", () -> WhiteConfig.lowFire, v -> WhiteConfig.lowFire = v);
        addToggle(leftCol, startY + 24, "No Hurt Cam", () -> WhiteConfig.noHurtCam, v -> WhiteConfig.noHurtCam = v);
        addToggle(leftCol, startY + 48, "Custom Hitboxes", () -> WhiteConfig.customHitboxes, v -> WhiteConfig.customHitboxes = v);
        addToggle(leftCol, startY + 72, "Aspect Ratio", () -> WhiteConfig.aspectRatio, v -> WhiteConfig.aspectRatio = v);

        // Ползунок растяга (от 0.50 до 1.50)
        double initialSlider = (WhiteConfig.aspectRatioValue - 0.5) / 1.0;
        this.addRenderableWidget(new AbstractSliderButton(leftCol, startY + 96, 150, 20,
                Component.literal(String.format("Растяг: %.2f", WhiteConfig.aspectRatioValue)), initialSlider) {
            @Override
            protected void updateMessage() {
                this.setMessage(Component.literal(String.format("Растяг: %.2f", WhiteConfig.aspectRatioValue)));
            }

            @Override
            protected void applyValue() {
                WhiteConfig.aspectRatioValue = (float) (0.5 + this.value * 1.0);
            }
        });

        // Правая колонка: HUD
        addToggle(rightCol, startY, "Armor HUD", () -> WhiteConfig.armorHud, v -> WhiteConfig.armorHud = v);
        addToggle(rightCol, startY + 24, "Potion HUD", () -> WhiteConfig.potionHud, v -> WhiteConfig.potionHud = v);
        addToggle(rightCol, startY + 48, "CPS Counter", () -> WhiteConfig.cpsHud, v -> WhiteConfig.cpsHud = v);
        addToggle(rightCol, startY + 72, "Ping HUD", () -> WhiteConfig.pingHud, v -> WhiteConfig.pingHud = v);
        addToggle(rightCol, startY + 96, "Consumables HUD", () -> WhiteConfig.consumablesHud, v -> WhiteConfig.consumablesHud = v);
        addToggle(rightCol, startY + 120, "Target HUD", () -> WhiteConfig.targetHud, v -> WhiteConfig.targetHud = v);

        // Кнопка закрытия
        this.addRenderableWidget(Button.builder(Component.literal("Готово"), btn -> this.onClose())
                .bounds(centerX - 75, startY + 155, 150, 20)
                .build());
    }

    private void addToggle(int x, int y, String label, java.util.function.BooleanSupplier getter, java.util.function.Consumer<Boolean> setter) {
        this.addRenderableWidget(Button.builder(getButtonLabel(label, getter.getAsBoolean()), btn -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            btn.setMessage(getButtonLabel(label, next));
        }).bounds(x, y, 150, 20).build());
    }

    private Component getButtonLabel(String name, boolean state) {
        return Component.literal(name + ": " + (state ? "§aВКЛ" : "§cВЫКЛ"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0x70000000);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, "White Client (bcvwhite)", this.width / 2, this.height / 2 - 115, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
