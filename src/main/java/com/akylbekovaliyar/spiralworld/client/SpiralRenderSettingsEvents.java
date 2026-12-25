package com.akylbekovaliyar.spiralworld.client;

import com.akylbekovaliyar.spiralworld.SpiralWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SpiralWorld.MOD_ID, value = Dist.CLIENT)
public final class SpiralRenderSettingsEvents {
    private SpiralRenderSettingsEvents() {}

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof VideoSettingsScreen)) return;

        SpiralRenderConfig.load();
        var screen = event.getScreen();
        int x = screen.width / 2 - 100;
        int y = screen.height - 52;
        event.addListener(Button.builder(
                net.minecraft.network.chat.Component.literal("Spiral Render"),
                button -> Minecraft.getInstance().setScreen(new SpiralRenderScreen(screen)))
                .bounds(x, y, 200, 20).build());
    }
}
