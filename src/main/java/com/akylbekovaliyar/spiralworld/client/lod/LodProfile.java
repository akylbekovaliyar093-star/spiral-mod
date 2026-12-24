package com.akylbekovaliyar.spiralworld.client.lod;

/**
 * Distance bands requested for Spiral Render.
 *
 * The grid describes the target sampling/detail level used by the distant
 * terrain representation. It must not modify Minecraft's source block textures.
 */
public final class LodProfile {
    private LodProfile() {
    }

    public static int gridSizeForDistance(int distanceInChunks) {
        if (distanceInChunks < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        if (distanceInChunks < 512) {
            return 0; // Full detail: use the normal terrain representation.
        }
        if (distanceInChunks < 1024) {
            return 8;
        }
        if (distanceInChunks < 2048) {
            return 4;
        }
        if (distanceInChunks < 3072) {
            return 2;
        }
        return 1;
    }
}
