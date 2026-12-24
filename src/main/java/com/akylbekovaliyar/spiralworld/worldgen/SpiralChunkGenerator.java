package com.akylbekovaliyar.spiralworld.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.StructureManager;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.BiomeManager;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class SpiralChunkGenerator extends ChunkGenerator {
    public static final MapCodec<SpiralChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
            Codec.STRING.optionalFieldOf("spiral_type", "rings").forGetter(generator -> generator.spiralType)
        ).apply(instance, SpiralChunkGenerator::new)
    );

    private static final int SEA_LEVEL = 63;
    private static final int MIN_Y = -64;
    private static final int WORLD_HEIGHT = 384;
    private static final double SPIRAL_GROWTH = 14.0;
    private static final double SPIRAL_WIDTH = 34.0;
    private final String spiralType;\n\n    public String getSpiralType() {\n        return this.spiralType;\n    }

    public SpiralChunkGenerator(BiomeSource biomeSource, String spiralType) {
        super(biomeSource);
        this.spiralType = spiralType.equals("spiral") ? "spiral" : "rings";
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /*
     * Distance to an Archimedean spiral. The spiral is the coastline shape:
     * land lies in a broad band around the curve, while everything outside
     * that band becomes ocean. Checking several turns avoids gaps at 0/2PI.
     */
    private double spiralDistance(double x, double z) {
        double radius = Math.sqrt(x * x + z * z);
        double angle = Math.atan2(z, x);
        if (angle < 0.0) angle += Math.PI * 2.0;
        double nearest = Double.MAX_VALUE;
        for (int turn = 0; turn <= 18; turn++) {
            double pathRadius = 18.0 + SPIRAL_GROWTH * (angle + Math.PI * 2.0 * turn);
            nearest = Math.min(nearest, Math.abs(radius - pathRadius));
        }
        return nearest;
    }

    private double terrainNoise(int x, int z) {
        double broad = Math.sin(x * 0.0065) * Math.cos(z * 0.0071) * 8.0;
        double hills = Math.sin(x * 0.021 + z * 0.009) * Math.cos(z * 0.019 - x * 0.008) * 5.0;
        double detail = Math.sin(x * 0.071) * Math.cos(z * 0.063) * 1.5;
        return broad + hills + detail;
    }

    private double signedCoastDistance(int x, int z) {
        if ("spiral".equals(spiralType)) {
            return SPIRAL_WIDTH - spiralDistance(x, z);
        }
        double radius = Math.sqrt((double) x * x + (double) z * z);
        double ringPhase = Math.abs((radius + 24.0) % 150.0 - 75.0);
        return 29.0 - ringPhase;
    }

    private boolean isLand(int x, int z) {
        return signedCoastDistance(x, z) >= 0.0;
    }

    private double smoothStep(double value) {
        double t = Math.max(0.0, Math.min(1.0, value));
        return t * t * (3.0 - 2.0 * t);
    }

    private int surfaceHeight(int x, int z) {
        double coast = signedCoastDistance(x, z);
        double noise = terrainNoise(x, z);
        // A broad underwater shelf rises gradually into a sandy beach,
        // then blends into the normal hilly inland terrain.
        double shoreline = smoothStep((coast + 16.0) / 28.0);
        double inland = smoothStep((coast - 3.0) / 29.0);
        double height = SEA_LEVEL - 15.0 + shoreline * 13.0 + inland * 13.0;
        height += noise * (0.25 + shoreline * 0.75);
        return (int) Math.round(height);
    }

    private BlockState surfaceBlock(boolean land, int x, int z, int y, int surface) {
        double coast = signedCoastDistance(x, z);
        if (!land) return Blocks.SAND.defaultBlockState();
        // Sandy shoreline strip on the land side; grass begins farther inland.
        if (coast < 9.0 && y >= surface - 2) return Blocks.SAND.defaultBlockState();
        if (y >= surface - 1) return Blocks.GRASS_BLOCK.defaultBlockState();
        if (y >= surface - 4) return Blocks.DIRT.defaultBlockState();
        return y < -8 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState();
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState,
            StructureManager structureManager, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int worldX = chunkPos.getMinBlockX() + localX;
                int worldZ = chunkPos.getMinBlockZ() + localZ;
                boolean land = isLand(worldX, worldZ);
                int surface = surfaceHeight(worldX, worldZ);
                for (int y = MIN_Y; y <= Math.max(surface, SEA_LEVEL); y++) {
                    BlockState state;
                    if (y == MIN_Y) {
                        state = Blocks.BEDROCK.defaultBlockState();
                    } else if (y > surface && y <= SEA_LEVEL) {
                        state = Blocks.WATER.defaultBlockState();
                    } else if (y == surface) {
                        state = land ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.SAND.defaultBlockState();
                    } else {
                        state = surfaceBlock(land, worldX, worldZ, y, surface);
                    }
                    pos.set(worldX, y, worldZ);
                    chunk.setBlockState(pos, state, 0);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState,
            BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk) {
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structureManager,
            RandomState randomState, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public int getGenDepth() {
        return WORLD_HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return SEA_LEVEL;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types heightmap,
            LevelHeightAccessor level, RandomState randomState) {
        return Math.max(surfaceHeight(x, z), SEA_LEVEL) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState randomState) {
        int minY = level.getMinY();
        BlockState[] states = new BlockState[level.getHeight()];
        for (int i = 0; i < states.length; i++) {
            states[i] = Blocks.AIR.defaultBlockState();
        }
        boolean land = isLand(x, z);
        int surface = surfaceHeight(x, z);
        for (int y = minY; y <= Math.max(surface, SEA_LEVEL) && y < minY + states.length; y++) {
            BlockState state;
            if (y == MIN_Y) state = Blocks.BEDROCK.defaultBlockState();
            else if (y > surface && y <= SEA_LEVEL) state = Blocks.WATER.defaultBlockState();
            else if (y == surface) state = land ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.SAND.defaultBlockState();
            else state = surfaceBlock(land, x, z, y, surface);
            states[y - minY] = state;
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState randomState, BlockPos pos) {
        info.add("Spiral World: " + spiralType);
    }
}
