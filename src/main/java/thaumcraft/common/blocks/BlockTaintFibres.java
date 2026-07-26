package thaumcraft.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.common.world.TaintSpread;

public final class BlockTaintFibres extends Block {
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 2, 16);

    public BlockTaintFibres(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level,
            BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void randomTick(
            BlockState state, ServerLevel level,
            BlockPos pos, RandomSource random) {
        if (!TaintSpread.isTainted(level, pos)
                || !TaintSpread.hasNonTaintSolidSupport(level, pos)) {
            level.removeBlock(pos, false);
            return;
        }
        TaintSpread.taintBiomeSpread(level, pos, random);
        TaintSpread.spreadFibresOrMaterial(level, pos, random);
    }
}
