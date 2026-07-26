package thaumcraft.common.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import thaumcraft.common.registry.ModBlocks;

/**
 * Modern equivalent of BiomeTaint.decorate: one or two taint blobs and ten
 * surface-fibre placement attempts per decorated chunk.
 */
public final class TaintSurfaceFeature
        extends Feature<NoneFeatureConfiguration> {
    public TaintSurfaceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(
            FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean placed = false;

        int blobs = random.nextInt(3);
        for (int blob = 0; blob < blobs; blob++) {
            int centerX = origin.getX() + random.nextInt(16);
            int centerZ = origin.getZ() + random.nextInt(16);
            int radius = 2 + random.nextInt(2);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz > radius * radius
                            || random.nextInt(4) == 0) {
                        continue;
                    }
                    BlockPos surface = surface(level, centerX + dx, centerZ + dz);
                    if (canTaint(level.getBlockState(surface))) {
                        level.setBlock(surface,
                                random.nextInt(5) == 0
                                        ? ModBlocks.TAINT_FIBROUS.get()
                                                .defaultBlockState()
                                        : ModBlocks.TAINT_SOIL.get()
                                                .defaultBlockState(),
                                2);
                        placed = true;
                    }
                }
            }
        }

        for (int attempt = 0; attempt < 10; attempt++) {
            int x = origin.getX() + random.nextInt(16);
            int z = origin.getZ() + random.nextInt(16);
            BlockPos ground = surface(level, x, z);
            BlockPos above = ground.above();
            if (canTaint(level.getBlockState(ground))
                    && level.getBlockState(above).canBeReplaced()) {
                level.setBlock(above,
                        ModBlocks.TAINT_FIBRES.get().defaultBlockState(), 2);
                placed = true;
            }
        }
        return placed;
    }

    private static BlockPos surface(WorldGenLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
        return new BlockPos(x, y, z);
    }

    private static boolean canTaint(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.MUD);
    }
}
