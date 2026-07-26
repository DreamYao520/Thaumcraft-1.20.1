package thaumcraft.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.common.world.TaintSpread;
import thaumcraft.common.registry.ModBlocks;

public final class BlockTaint extends Block {
    public enum Kind {
        FIBROUS,
        SOIL,
        CRUSTED
    }

    private final Kind kind;

    public BlockTaint(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public void randomTick(
            BlockState state, ServerLevel level,
            BlockPos pos, RandomSource random) {
        if (kind == Kind.CRUSTED) {
            return;
        }
        TaintSpread.taintBiomeSpread(level, pos, random);
        if (TaintSpread.isTainted(level, pos)) {
            TaintSpread.spreadFibresOrMaterial(level, pos, random);
            if (kind == Kind.FIBROUS && surroundedByFibrous(level, pos)) {
                level.setBlock(pos,
                        ModBlocks.FLUX_GOO.get().defaultBlockState()
                                .setValue(AbstractFluxBlock.LEVEL, 7),
                        3);
            }
        } else if (kind == Kind.FIBROUS && random.nextInt(20) == 0) {
            level.setBlock(pos,
                    ModBlocks.FLUX_GOO.get().defaultBlockState()
                            .setValue(AbstractFluxBlock.LEVEL, 7),
                    3);
        } else if (kind == Kind.SOIL && random.nextInt(10) == 0) {
            level.setBlock(pos,
                    net.minecraft.world.level.block.Blocks.DIRT
                            .defaultBlockState(),
                    3);
        }
    }

    private static boolean surroundedByFibrous(
            ServerLevel level, BlockPos pos) {
        if (!level.getBlockState(pos.above()).is(
                ModBlocks.TAINT_FIBROUS.get())) {
            return false;
        }
        for (net.minecraft.core.Direction direction
                : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(pos.relative(direction)).is(
                    ModBlocks.TAINT_FIBROUS.get())) {
                return false;
            }
        }
        return true;
    }
}
