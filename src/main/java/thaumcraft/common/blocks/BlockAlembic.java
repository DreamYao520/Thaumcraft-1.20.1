package thaumcraft.common.blocks;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.common.items.ItemEssence;
import thaumcraft.common.tiles.TileAlembic;

public final class BlockAlembic extends BaseEntityBlock {
    public BlockAlembic(Properties properties) { super(properties); }
    @Override public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    @Nullable @Override public BlockEntity newBlockEntity(
            BlockPos pos, BlockState state) {
        return new TileAlembic(pos, state);
    }
    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(
                type, thaumcraft.common.registry.ModBlockEntities.ALEMBIC.get(),
                TileAlembic::serverTick);
    }
    @Override public InteractionResult use(BlockState state, Level level,
            BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TileAlembic alembic)
                || !(player.getItemInHand(hand).getItem() instanceof ItemEssence)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ItemStack held = player.getItemInHand(hand);
        ItemStack replacement;
        if (ItemEssence.isEmpty(held)) {
            replacement = alembic.extractPhial();
            if (replacement.isEmpty()) return InteractionResult.PASS;
        } else {
            if (!alembic.insertEssentia(
                    ItemEssence.getAspect(held), ItemEssence.getAmount(held))) {
                return InteractionResult.PASS;
            }
            replacement = new ItemStack(held.getItem());
        }
        held.shrink(1);
        if (held.isEmpty()) player.setItemInHand(hand, replacement);
        else if (!player.getInventory().add(replacement)) player.drop(replacement, false);
        return InteractionResult.CONSUME;
    }
}
