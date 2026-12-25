package com.akylbekovaliyar.spiralworld.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SpiralRenderScreen extends Screen {
    private final Screen parent;

    public SpiralRenderScreen(Screen parent) {
        super(Component.literal("Spiral Render"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 62;
        this.addRenderableWidget(Button.builder(enabledText(), b -> {
            SpiralRenderConfig.enabled = !SpiralRenderConfig.enabled;
            SpiralRenderConfig.save();
            b.setMessage(enabledText());
        }).bounds(cx - 155, y, 310, 20).build());

        this.addRenderableWidget(Button.builder(distanceText(), b -> {
            SpiralRenderConfig.renderDistance = next(SpiralRenderConfig.renderDistance, 512, 4096, 512);
            SpiralRenderConfig.save();
            b.setMessage(distanceText());
        }).bounds(cx - 155, y + 27, 310, 20).build());

        this.addRenderableWidget(Button.builder(budgetText(), b -> {
            SpiralRenderConfig.visibleChunkBudget = next(SpiralRenderConfig.visibleChunkBudget, 64, 4096, 64);
            SpiralRenderConfig.save();
            b.setMessage(budgetText());
        }).bounds(cx - 155, y + 54, 310, 20).build());

        this.addRenderableWidget(Button.builder(rateText(), b -> {
            SpiralRenderConfig.chunksPerSecond = next(SpiralRenderConfig.chunksPerSecond, 1, 256, 16);
            SpiralRenderConfig.save();
            b.setMessage(rateText());
        }).bounds(cx - 155, y + 81, 310, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Назад"), b -> this.minecraft.setScreen(parent))
                .bounds(cx - 100, y + 116, 200, 20).build());
    }

    private static int next(int value, int min, int max, int step) {
        return value >= max ? min : Math.min(max, value + step);
    }

    private static Component enabledText() {
        return Component.literal("Spiral Render: " + (SpiralRenderConfig.enabled ? "ВКЛ" : "ВЫКЛ"));
    }
    private static Component distanceText() {
        return Component.literal("Дальность: " + SpiralRenderConfig.renderDistance + " чанков");
    }
    private static Component budgetText() {
        return Component.literal("Бюджет видимых чанков: " + SpiralRenderConfig.visibleChunkBudget);
    }
    private static Component rateText() {
        return Component.literal("Обработка: " + SpiralRenderConfig.chunksPerSecond + " чанков/с");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xC0101010);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 91, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.literal("Настройки сохраняются автоматически"),
                this.width / 2, this.height / 2 + 77, 0xA0A0A0);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
