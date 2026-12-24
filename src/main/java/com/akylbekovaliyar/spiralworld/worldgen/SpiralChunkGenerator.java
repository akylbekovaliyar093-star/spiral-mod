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
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.NoiseColumn;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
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
    private final String spiralType;

    public SpiralChunkGenerator(BiomeSource biomeSource, String spiralType) {
        super(biomeSource);
        this.spiralType = spiralType.equals("spiral") ? "spiral" : "rings";
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private int surfaceHeight(int x, int z) {
        double radius = Math.sqrt((double) x * x + (double) z * z);
        double angle = Math.atan2(z, x);
        double pattern;
        if ("spiral".equals(spiralType)) {
            pattern = Math.sin(radius * 0.035 - angle * 2.6);
        } else {
            pattern = Math.sin(radius * 0.045);
        }
        double detail = Math.sin(x * 0.035) * Math.cos(z * 0.031) * 3.0;
        return (int) Math.round(SEA_LEVEL - 5 + pattern * 17.0 + detail);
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
                int surface = surfaceHeight(worldX, worldZ);
                boolean land = surface > SEA_LEVEL + 1;
                for (int y = MIN_Y; y <= Math.max(surface, SEA_LEVEL); y++) {
                    BlockState state;
                    if (y == MIN_Y) {
                        state = Blocks.BEDROCK.defaultBlockState();
                    } else if (y > surface && y <= SEA_LEVEL) {
                        state = Blocks.WATER.defaultBlockState();
                    } else if (y == surface) {
                        state = land ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.SAND.defaultBlockState();
                    } else if (y >= surface - 3) {
                        state = land ? Blocks.DIRT.defaultBlockState() : Blocks.SAND.defaultBlockState();
                    } else if (y < -8) {
                        state = Blocks.DEEPSLATE.defaultBlockState();
                    } else {
                        state = Blocks.STONE.defaultBlockState();
                    }
                    pos.set(worldX, y, worldZ);
                    chunk.setBlockState(pos, state, false);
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
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[level.getHeight()];
        for (int i = 0; i < states.length; i++) {
            states[i] = Blocks.AIR.defaultBlockState();
        }
        int surface = surfaceHeight(x, z);
        for (int y = minY; y <= Math.max(surface, SEA_LEVEL) && y < minY + states.length; y++) {
            BlockState state;
            if (y == MIN_Y) state = Blocks.BEDROCK.defaultBlockState();
            else if (y > surface && y <= SEA_LEVEL) state = Blocks.WATER.defaultBlockState();
            else if (y == surface) state = surface > SEA_LEVEL + 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.SAND.defaultBlockState();
            else if (y >= surface - 3) state = surface > SEA_LEVEL + 1 ? Blocks.DIRT.defaultBlockState() : Blocks.SAND.defaultBlockState();
            else state = y < -8 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState();
            states[y - minY] = state;
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState randomState, BlockPos pos) {
        info.add("Spiral World: " + spiralType);
    }
}
