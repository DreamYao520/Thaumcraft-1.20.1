package thaumcraft.common.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import thaumcraft.common.registry.ModBlocks;

public final class OuterLandsMazeFeature
        extends Feature<NoneFeatureConfiguration> {
    private static final int FLOOR_Y = 48;
    private static final int CEILING_Y = 56;

    public OuterLandsMazeFeature(
            Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(
            FeaturePlaceContext<NoneFeatureConfiguration> context) {
        int chunkX = context.origin().getX() >> 4;
        int chunkZ = context.origin().getZ() >> 4;
        return generate(context.level(), new ChunkPos(chunkX, chunkZ));
    }

    public static boolean generate(WorldGenLevel level, ChunkPos chunkPos) {
        return generate(chunkPos,
                (pos, state) -> level.setBlock(pos, state, 2));
    }

    public static boolean generate(ChunkAccess chunk) {
        return generate(chunk.getPos(),
                (pos, state) -> chunk.setBlockState(pos, state, false));
    }

    private static boolean generate(
            ChunkPos chunkPos,
            BlockPlacer placer) {
        int chunkX = chunkPos.x;
        int chunkZ = chunkPos.z;
        int minX = chunkX << 4;
        int minZ = chunkZ << 4;
        BlockState stone = ModBlocks.ELDRITCH_STONE.get().defaultBlockState();
        BlockState glyph = ModBlocks.ELDRITCH_GLYPH.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                BlockState floor = isGlyph(chunkX, chunkZ, x, z)
                        ? glyph : stone;
                placer.set(cursor.set(minX + x, FLOOR_Y, minZ + z), floor);
                placer.set(cursor.set(minX + x, CEILING_Y, minZ + z), stone);
                for (int y = FLOOR_Y + 1; y < CEILING_Y; y++) {
                    placer.set(cursor.set(minX + x, y, minZ + z),
                            net.minecraft.world.level.block.Blocks.AIR
                                    .defaultBlockState());
                }
            }
        }

        for (int i = 0; i < 16; i++) {
            if (i < 6 || i > 9) {
                wallColumn(placer, cursor, minX + i, minZ, stone, glyph);
                wallColumn(placer, cursor, minX + i, minZ + 15, stone, glyph);
                wallColumn(placer, cursor, minX, minZ + i, stone, glyph);
                wallColumn(placer, cursor, minX + 15, minZ + i, stone, glyph);
            }
        }

        boolean vertical = ((chunkX * 31 + chunkZ * 17) & 1) == 0;
        int opening = Math.floorMod(chunkX * 13 + chunkZ * 7, 8) + 4;
        for (int i = 1; i < 15; i++) {
            if (Math.abs(i - opening) <= 1) {
                continue;
            }
            int x = vertical ? 8 : i;
            int z = vertical ? i : 8;
            wallColumn(placer, cursor, minX + x, minZ + z, stone, glyph);
        }
        return true;
    }

    private static void wallColumn(
            BlockPlacer placer,
            BlockPos.MutableBlockPos cursor,
            int x,
            int z,
            BlockState stone,
            BlockState glyph) {
        for (int y = FLOOR_Y + 1; y < CEILING_Y; y++) {
            placer.set(cursor.set(x, y, z),
                    y == FLOOR_Y + 3 ? glyph : stone);
        }
    }

    private static boolean isGlyph(
            int chunkX,
            int chunkZ,
            int localX,
            int localZ) {
        return localX == 8 && localZ == 8
                && Math.floorMod(chunkX * 37 + chunkZ * 19, 5) == 0;
    }

    @FunctionalInterface
    private interface BlockPlacer {
        void set(BlockPos pos, BlockState state);
    }
}
