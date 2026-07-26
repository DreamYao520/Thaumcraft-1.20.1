package thaumcraft.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.common.lib.research.ResearchService;
import thaumcraft.common.registry.ModBlocks;
import thaumcraft.common.world.ModDimensions;

public final class BlockEldritchPortal extends Block {
    private static final String RETURN_POS = "ThaumcraftOuterReturnPos";
    private static final int OUTER_Y = 49;

    public BlockEldritchPortal(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            net.minecraft.world.level.BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity) {
        if (!(entity instanceof ServerPlayer player)
                || player.isPassenger()
                || player.isVehicle()
                || player.isOnPortalCooldown()) {
            return;
        }
        ServerLevel current = player.serverLevel();
        boolean leaving = current.dimension().equals(ModDimensions.OUTER_LANDS);
        ServerLevel target = player.getServer().getLevel(
                leaving ? Level.OVERWORLD : ModDimensions.OUTER_LANDS);
        if (target == null) {
            player.displayClientMessage(
                    Component.translatable(
                            "message.thaumcraft.outer_lands_unavailable"),
                    true);
            return;
        }

        CompoundTag data = player.getPersistentData();
        BlockPos destination;
        if (leaving) {
            destination = data.contains(RETURN_POS)
                    ? BlockPos.of(data.getLong(RETURN_POS))
                    : target.getSharedSpawnPos();
        } else {
            data.putLong(RETURN_POS, pos.asLong());
            destination = new BlockPos(
                    Math.max(-29_999_000, Math.min(29_999_000, pos.getX())),
                    OUTER_Y,
                    Math.max(-29_999_000, Math.min(29_999_000, pos.getZ())));
            target.getChunkAt(destination);
            buildOuterGateway(target, destination);
        }

        player.setPortalCooldown();
        player.teleportTo(
                target,
                destination.getX() + 1.5D,
                destination.getY() + 1.0D,
                destination.getZ() + 0.5D,
                player.getYRot(),
                player.getXRot());
        if (!leaving) {
            ResearchService.complete(player, "ENTEROUTER");
            player.displayClientMessage(
                    Component.translatable(
                            "message.thaumcraft.enter_outer_lands"),
                    false);
        } else {
            player.displayClientMessage(
                    Component.translatable(
                            "message.thaumcraft.leave_outer_lands"),
                    false);
        }
    }

    @Override
    public void animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource random) {
        for (int i = 0; i < 3; i++) {
            level.addParticle(
                    ParticleTypes.PORTAL,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + random.nextDouble(),
                    pos.getZ() + random.nextDouble(),
                    (random.nextDouble() - 0.5D) * 0.2D,
                    (random.nextDouble() - 0.5D) * 0.2D,
                    (random.nextDouble() - 0.5D) * 0.2D);
        }
    }

    private static void buildOuterGateway(
            ServerLevel level,
            BlockPos portalPos) {
        BlockState stone = ModBlocks.ELDRITCH_STONE.get().defaultBlockState();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                level.setBlock(portalPos.offset(x, -1, z), stone, 3);
            }
        }
        level.setBlock(portalPos,
                ModBlocks.ELDRITCH_PORTAL.get().defaultBlockState(), 3);
        level.setBlock(portalPos.above(),
                net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
                3);
        level.setBlock(portalPos.above(2),
                net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
                3);
    }
}
