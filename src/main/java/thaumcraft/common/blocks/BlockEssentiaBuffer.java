package thaumcraft.common.blocks;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.common.registry.ModBlockEntities;
import thaumcraft.common.tiles.TileEssentiaBuffer;

public final class BlockEssentiaBuffer extends BaseEntityBlock {
    public BlockEssentiaBuffer(Properties properties) { super(properties); }
    @Override public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    @Nullable @Override public BlockEntity newBlockEntity(
            BlockPos pos, BlockState state) {
        return new TileEssentiaBuffer(pos, state);
    }
    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(
                type, ModBlockEntities.ESSENTIA_BUFFER.get(),
                TileEssentiaBuffer::serverTick);
    }
}
