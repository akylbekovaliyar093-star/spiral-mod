package com.akylbekovaliyar.spiralworld.client;

import com.akylbekovaliyar.spiralworld.worldgen.SpiralChunkGenerator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;

public final class SpiralPresetScreen extends Screen {
    private final CreateWorldScreen parent;
    private final WorldCreationContext context;
    private String selectedType;

    public SpiralPresetScreen(CreateWorldScreen parent, WorldCreationContext context) {
        super(Component.literal("Настройка спирального мира"));
        this.parent = parent;
        this.context = context;
        this.selectedType = context.selectedDimensions().overworld()
                .map(LevelStem::generator)
                .filter(SpiralChunkGenerator.class::isInstance)
                .map(SpiralChunkGenerator.class::cast)
                .map(SpiralChunkGenerator::getSpiralType)
                .orElse("rings");
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        this.addRenderableWidget(Button.builder(
                Component.literal("Кольцевая спираль" + (selectedType.equals("rings") ? "  ✓" : "")),
                button -> choose("rings"))
                .bounds(center - 105, this.height / 2 - 28, 210, 24).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Архимедова спираль" + (selectedType.equals("spiral") ? "  ✓" : "")),
                button -> choose("spiral"))
                .bounds(center - 105, this.height / 2 + 4, 210, 24).build());

        this.addRenderableWidget(Button.builder(Component.literal("Назад"),
                button -> this.minecraft.setScreen(parent))
                .bounds(center - 105, this.height / 2 + 42, 210, 20).build());
    }

    private void choose(String type) {
        this.selectedType = type;
        parent.getUiState().updateDimensions((registryAccess, dimensions) -> {
            BiomeSource biomeSource = dimensions.overworld()
                    .map(LevelStem::generator)
                    .map(generator -> generator.getBiomeSource())
                    .orElseThrow();
            return dimensions.replaceOverworldGenerator(
                    registryAccess, new SpiralChunkGenerator(biomeSource, type));
        });
        this.minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 76, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.literal("Выбери форму суши и океана:"), this.width / 2,
                this.height / 2 - 52, 0xBFBFBF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
