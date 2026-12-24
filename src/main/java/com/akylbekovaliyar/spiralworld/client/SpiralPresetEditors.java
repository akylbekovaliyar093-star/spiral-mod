package com.akylbekovaliyar.spiralworld.client;

import com.akylbekovaliyar.spiralworld.SpiralWorld;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterPresetEditorsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SpiralWorld.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SpiralPresetEditors {
    private static final ResourceKey<WorldPreset> SPIRAL_WORLD =
            ResourceKey.create(Registries.WORLD_PRESET,
                    Identifier.fromNamespaceAndPath(SpiralWorld.MOD_ID, "spiral_world"));

    private SpiralPresetEditors() {}

    @SubscribeEvent
    public static void registerPresetEditors(RegisterPresetEditorsEvent event) {
        event.register(SPIRAL_WORLD, SpiralPresetScreen::new);
    }
}
