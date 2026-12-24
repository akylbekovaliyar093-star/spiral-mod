package com.akylbekovaliyar.spiralworld;

import com.akylbekovaliyar.spiralworld.worldgen.SpiralChunkGenerator;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.RegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(SpiralWorld.MOD_ID)
public final class SpiralWorld {
    public static final String MOD_ID = "spiralworld";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public SpiralWorld() {
        LOGGER.info("Spiral World initialized.");
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent
        public static void registerWorldgen(RegisterEvent event) {
            event.register(Registries.CHUNK_GENERATOR, helper ->
                helper.register(ResourceLocation.fromNamespaceAndPath(MOD_ID, "spiral"), SpiralChunkGenerator.CODEC)
            );
        }
    }
}
