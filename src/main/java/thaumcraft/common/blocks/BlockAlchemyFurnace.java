package thaumcraft.common.blocks;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.common.registry.ModBlockEntities;
import thaumcraft.common.tiles.TileAlchemyFurnace;

public final class BlockAlchemyFurnace extends BaseEntityBlock {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    public BlockAlchemyFurnace(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
    @Override public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    @Nullable @Override public BlockEntity newBlockEntity(
            BlockPos pos, BlockState state) {
        return new TileAlchemyFurnace(pos, state);
    }
    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(
                type, ModBlockEntities.ALCHEMY_FURNACE.get(),
                TileAlchemyFurnace::serverTick);
    }

    @Override public InteractionResult use(BlockState state, Level level,
            BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TileAlchemyFurnace furnace)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            if (player.isShiftKeyDown()) {
                ItemStack removed = furnace.removeLast();
                if (!removed.isEmpty() && !player.getInventory().add(removed)) {
                    player.drop(removed, false);
                }
            } else {
                player.displayClientMessage(Component.translatable(
                        "message.thaumcraft.alchemy_furnace.status",
                        furnace.getStoredEssentia(), furnace.getCookTime(),
                        furnace.getBurnTime()), true);
            }
            return InteractionResult.CONSUME;
        }
        return furnace.insertOne(held)
                ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos,
            BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())
                && level.getBlockEntity(pos) instanceof TileAlchemyFurnace tile) {
            Containers.dropContents(level, pos, tile);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }
}
