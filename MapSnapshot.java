package com.example.mapa3d.map;

import com.example.mapa3d.config.MapConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.PlantBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.WorldChunk;

/** Foto de la superficie: altura y color de cada columna alrededor del centro. */
public class MapSnapshot {
    public static final int EMPTY = Integer.MIN_VALUE;

    public final int centerX, centerZ, radius, size;
    public final int[] height;
    public final int[] color;
    public int minHeight = 0;

    private MapSnapshot(int centerX, int centerZ, int radius) {
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.radius = radius;
        this.size = radius * 2 + 1;
        this.height = new int[size * size];
        this.color = new int[size * size];
    }

    public int index(int ix, int iz) { return iz * size + ix; }

    public static MapSnapshot capture(ClientWorld world, int centerX, int centerZ, int playerY) {
        MapConfig cfg = MapConfig.get();
        MapSnapshot s = new MapSnapshot(centerX, centerZ, cfg.radius);
        int min = Integer.MAX_VALUE;
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int iz = 0; iz < s.size; iz++) {
            for (int ix = 0; ix < s.size; ix++) {
                int i = s.index(ix, iz);
                s.height[i] = EMPTY;
                int x = centerX - s.radius + ix;
                int z = centerZ - s.radius + iz;
                // Solo se dibuja lo que el cliente tiene cargado
                if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
                WorldChunk chunk = world.getChunk(x >> 4, z >> 4);

                int y;
                if (world.getDimension().hasCeiling()) {
                    // Nether: busca el primer suelo bajo un hueco, cerca del jugador
                    y = playerY + 12;
                    pos.set(x, y, z);
                    while (y > world.getBottomY() && !world.getBlockState(pos).isAir()) pos.setY(--y);
                    while (y > world.getBottomY() && world.getBlockState(pos).isAir()) pos.setY(--y);
                } else {
                    y = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE, x & 15, z & 15);
                }

                // Baja saltando los bloques de capas ocultas
                pos.set(x, y, z);
                BlockState state = world.getBlockState(pos);
                while (y > world.getBottomY() && isHidden(world, pos, state, cfg)) {
                    pos.setY(--y);
                    state = world.getBlockState(pos);
                }
                MapColor mapColor = state.getMapColor(world, pos);
                if (mapColor == MapColor.CLEAR) continue;

                s.height[i] = y;
                s.color[i] = 0xFF000000 | mapColor.color;
                min = Math.min(min, y);
            }
        }
        s.minHeight = min == Integer.MAX_VALUE ? 0 : min;
        return s;
    }

    private static boolean isHidden(ClientWorld world, BlockPos pos, BlockState state, MapConfig cfg) {
        if (state.isAir() || state.getMapColor(world, pos) == MapColor.CLEAR) return true;
        if (!cfg.water && state.getFluidState().isIn(FluidTags.WATER)) return true;
        return !cfg.vegetation && (state.isIn(BlockTags.LEAVES) || state.isIn(BlockTags.LOGS)
                || state.getBlock() instanceof PlantBlock);
    }
}
