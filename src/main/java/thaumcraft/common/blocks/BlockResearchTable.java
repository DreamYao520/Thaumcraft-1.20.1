package thaumcraft.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import thaumcraft.common.container.ResearchTableMenu;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import thaumcraft.common.lib.research.ResearchService;

public final class BlockResearchTable extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
            box(0, 12, 0, 16, 16, 16),
            box(1, 0, 1, 4, 12, 4),
            box(1, 0, 12, 4, 12, 15),
            box(12, 0, 1, 15, 12, 4),
            box(12, 0, 12, 15, 12, 15),
            box(3, 4, 7, 13, 7, 9));

    public BlockResearchTable(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer,
                    new SimpleMenuProvider(
                            (id, inventory, owner) ->
                                    new ResearchTableMenu(id, inventory, pos),
                            Component.translatable(
                                    "container.thaumcraft.researchtable")),
                    buffer -> buffer.writeBlockPos(pos));
            ResearchService.complete(serverPlayer, "RESEARCH_TABLE");
            PlayerKnowledgeApi.sync(serverPlayer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public VoxelShape getShape(BlockState state,
            net.minecraft.world.level.BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return SHAPE;
    }
}
