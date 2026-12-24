package com.akylbekovaliyar.spiralworld;

import com.akylbekovaliyar.spiralworld.worldgen.SpiralChunkGenerator;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(SpiralWorld.MOD_ID)
public final class SpiralWorld {
    public static final String MOD_ID = "spiralworld";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public SpiralWorld() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::registerWorldgen);
        LOGGER.info("Spiral World initialized.");
    }

    private void registerWorldgen(RegisterEvent event) {
        event.register(Registries.CHUNK_GENERATOR, helper ->
            helper.register(Identifier.fromNamespaceAndPath(MOD_ID, "spiral"), SpiralChunkGenerator.CODEC)
        );
    }
}
