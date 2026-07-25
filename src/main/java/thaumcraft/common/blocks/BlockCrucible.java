package thaumcraft.common.blocks;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.common.registry.ModBlockEntities;
import thaumcraft.common.tiles.TileCrucible;
import thaumcraft.common.items.ItemEssence;

public final class BlockCrucible extends BaseEntityBlock {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3);

    public BlockCrucible(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileCrucible(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(
                type, ModBlockEntities.CRUCIBLE.get(), TileCrucible::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
            Player player, net.minecraft.world.InteractionHand hand,
            BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TileCrucible crucible)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (ItemEssence.isEmpty(held)) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            ItemStack filled = crucible.extractEssentiaPhial();
            if (filled.isEmpty()) return InteractionResult.PASS;
            held.shrink(1);
            if (held.isEmpty()) player.setItemInHand(hand, filled);
            else if (!player.getInventory().add(filled)) player.drop(filled, false);
            return InteractionResult.CONSUME;
        }
        if (held.is(Items.WATER_BUCKET) && crucible.fillWater()) {
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.is(Items.BUCKET) && crucible.drainWater()) {
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
                ItemStack water = new ItemStack(Items.WATER_BUCKET);
                if (held.isEmpty()) player.setItemInHand(hand, water);
                else if (!player.getInventory().add(water)) player.drop(water, false);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (player.isShiftKeyDown() && held.isEmpty()) {
            if (!level.isClientSide) crucible.empty();
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!held.isEmpty()) {
            boolean processed = level.isClientSide
                    || crucible.processOne(held, player instanceof ServerPlayer sp ? sp : null);
            return processed ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }
}
