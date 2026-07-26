package thaumcraft.common.blocks;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.common.tiles.TilePedestal;

public final class BlockPedestal extends BaseEntityBlock {
    public BlockPedestal(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TilePedestal(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TilePedestal pedestal)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ItemStack held = player.getItemInHand(hand);
        ItemStack stored = pedestal.getItem(0);
        if (!stored.isEmpty()) {
            ItemStack removed = pedestal.removeItemNoUpdate(0);
            if (!player.getInventory().add(removed)) player.drop(removed, false);
            pedestal.sync();
            return InteractionResult.CONSUME;
        }
        if (!held.isEmpty()) {
            pedestal.setItem(0, held.split(1));
            pedestal.sync();
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos,
            BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())) {
            if (level.getBlockEntity(pos) instanceof TilePedestal tile) {
                Containers.dropContents(level, pos, tile);
            }
            super.onRemove(state, level, pos, replacement, moving);
        }
    }
}
