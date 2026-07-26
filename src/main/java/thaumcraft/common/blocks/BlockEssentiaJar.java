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
import thaumcraft.common.items.ItemEssence;
import thaumcraft.common.tiles.TileEssentiaJar;

public final class BlockEssentiaJar extends BaseEntityBlock {
    public BlockEssentiaJar(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEssentiaJar(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TileEssentiaJar jar)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof ItemEssence)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player.isShiftKeyDown()) {
            jar.setFilter(ItemEssence.getAspect(held));
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    ItemEssence.getAspect(held) == null
                            ? "message.thaumcraft.jar.filter_cleared"
                            : "message.thaumcraft.jar.filter_set",
                    ItemEssence.getAspect(held) == null ? ""
                            : net.minecraft.network.chat.Component.translatable(
                                    ItemEssence.getAspect(held).getTranslationKey())), true);
            return InteractionResult.CONSUME;
        }
        if (ItemEssence.isEmpty(held)) {
            ItemStack filled = jar.extractPhial();
            if (filled.isEmpty()) return InteractionResult.PASS;
            held.shrink(1);
            if (held.isEmpty()) player.setItemInHand(hand, filled);
            else if (!player.getInventory().add(filled)) player.drop(filled, false);
            return InteractionResult.CONSUME;
        }
        if (jar.insert(ItemEssence.getAspect(held), ItemEssence.getAmount(held))) {
            held.shrink(1);
            ItemStack empty = new ItemStack(held.getItem());
            if (held.isEmpty()) player.setItemInHand(hand, empty);
            else if (!player.getInventory().add(empty)) player.drop(empty, false);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
