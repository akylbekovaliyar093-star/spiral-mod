package com.akylbekovaliyar.spiralworld.client.lod;

/**
 * Distance profile for Spiral Render.
 *
 * The grid value is the target detail grid from the project specification:
 * distant tiles use progressively simpler representations. The normal
 * Minecraft renderer remains responsible for the near field.
 */
public final class LodProfile {
    public static final int MAX_DISTANCE_CHUNKS = 4096;
    private static final int TRANSITION_WIDTH_CHUNKS = 32;

    private LodProfile() {
    }

    public enum Level {
        FULL_DETAIL(0, 511, 0),
        GRID_8(512, 1023, 8),
        GRID_4(1024, 2047, 4),
        GRID_2(2048, 3071, 2),
        GRID_1(3072, MAX_DISTANCE_CHUNKS, 1);

        private final int minDistance;
        private final int maxDistance;
        private final int gridSize;

        Level(int minDistance, int maxDistance, int gridSize) {
            this.minDistance = minDistance;
            this.maxDistance = maxDistance;
            this.gridSize = gridSize;
        }

        public int minDistance() {
            return minDistance;
        }

        public int maxDistance() {
            return maxDistance;
        }

        public int gridSize() {
            return gridSize;
        }
    }

    public static Level levelForDistance(int distanceInChunks) {
        if (distanceInChunks < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        if (distanceInChunks > MAX_DISTANCE_CHUNKS) {
            return null;
        }

        for (Level level : Level.values()) {
            if (distanceInChunks >= level.minDistance
                    && distanceInChunks <= level.maxDistance) {
                return level;
            }
        }
        return null;
    }

    /**
     * Returns the requested grid size, or zero for the vanilla full-detail
     * region and for positions outside the Spiral Render range.
     */
    public static int gridSizeForDistance(int distanceInChunks) {
        Level level = levelForDistance(distanceInChunks);
        return level == null ? 0 : level.gridSize();
    }

    /**
     * Blend factor for the transition into the next LOD band.
     * It rises smoothly from 0 to 1 over the final 32 chunks of a band.
     */
    public static float transitionToNextLevel(int distanceInChunks) {
        if (distanceInChunks < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        if (distanceInChunks > MAX_DISTANCE_CHUNKS - TRANSITION_WIDTH_CHUNKS) {
            return 0.0F;
        }

        Level level = levelForDistance(distanceInChunks);
        if (level == null || level == Level.GRID_1) {
            return 0.0F;
        }

        int transitionStart = level.maxDistance - TRANSITION_WIDTH_CHUNKS + 1;
        float t = (distanceInChunks - transitionStart)
                / (float) (TRANSITION_WIDTH_CHUNKS - 1);
        t = Math.max(0.0F, Math.min(1.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }
}
