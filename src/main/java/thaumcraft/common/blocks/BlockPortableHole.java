package thaumcraft.common.blocks;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.common.registry.ModBlockEntities;
import thaumcraft.common.registry.ModBlocks;
import thaumcraft.common.tiles.TilePortableHole;
import thaumcraft.common.lib.events.WardedBlockEvents;

public final class BlockPortableHole extends BaseEntityBlock {
    public BlockPortableHole(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TilePortableHole(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(
                type, ModBlockEntities.PORTABLE_HOLE.get(),
                TilePortableHole::serverTick);
    }

    public static int openLine(
            ServerLevel level, BlockPos start, Direction clickedFace,
            int maxDepth, int duration) {
        Direction direction = clickedFace.getOpposite();
        int opened = 0;
        for (int depth = 0; depth < maxDepth; depth++) {
            BlockPos pos = start.relative(direction, depth);
            BlockState original = level.getBlockState(pos);
            if (original.isAir()
                    || original.getDestroySpeed(level, pos) < 0
                    || level.getBlockEntity(pos) != null
                    || WardedBlockEvents.isWarded(level, pos)) {
                break;
            }
            level.setBlock(pos,
                    ModBlocks.PORTABLE_HOLE.get().defaultBlockState(), 3);
            if (level.getBlockEntity(pos) instanceof TilePortableHole hole) {
                hole.initialize(original, duration);
                opened++;
            } else {
                level.setBlock(pos, original, 3);
                break;
            }
        }
        return opened;
    }

    public static void restoreLine(
            ServerLevel level, BlockPos start,
            Direction clickedFace, int length) {
        Direction direction = clickedFace.getOpposite();
        for (int depth = 0; depth < length; depth++) {
            BlockPos pos = start.relative(direction, depth);
            if (level.getBlockEntity(pos) instanceof TilePortableHole hole) {
                hole.restoreNow();
            }
        }
    }
}
