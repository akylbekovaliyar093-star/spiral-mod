package com.akylbekovaliyar.spiralworld.client;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Persistent client-side settings for the future distant renderer. */
public final class SpiralRenderConfig {
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("spiralworld-client.properties");

    public static boolean enabled = true;
    public static int renderDistance = 4096;
    public static int visibleChunkBudget = 1024;
    public static int chunksPerSecond = 32;

    private SpiralRenderConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            renderDistance = clamp(parse(p, "renderDistance", 4096), 512, 4096);
            visibleChunkBudget = clamp(parse(p, "visibleChunkBudget", 1024), 64, 4096);
            chunksPerSecond = clamp(parse(p, "chunksPerSecond", 32), 1, 256);
        } catch (IOException e) {
            enabled = true;
            renderDistance = 4096;
            visibleChunkBudget = 1024;
            chunksPerSecond = 32;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("renderDistance", Integer.toString(renderDistance));
        p.setProperty("visibleChunkBudget", Integer.toString(visibleChunkBudget));
        p.setProperty("chunksPerSecond", Integer.toString(chunksPerSecond));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "Spiral World client settings");
            }
        } catch (IOException ignored) {
        }
    }

    private static int parse(Properties p, String key, int fallback) {
        try { return Integer.parseInt(p.getProperty(key, Integer.toString(fallback))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
