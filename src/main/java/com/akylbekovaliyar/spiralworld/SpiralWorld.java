package com.akylbekovaliyar.spiralworld;

import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(SpiralWorld.MOD_ID)
public final class SpiralWorld {
    public static final String MOD_ID = "spiralworld";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public SpiralWorld() {
        LOGGER.info("Spiral World initialized. Custom terrain and Spiral Render are under development.");
    }
}
