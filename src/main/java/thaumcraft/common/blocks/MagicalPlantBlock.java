package thaumcraft.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class MagicalPlantBlock extends BushBlock {
    public enum Kind {
        SHIMMERLEAF,
        CINDERPEARL
    }

    private static final VoxelShape SHAPE =
            Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);
    private final Kind kind;

    public MagicalPlantBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    protected boolean mayPlaceOn(
            BlockState state,
            BlockGetter level,
            BlockPos pos) {
        if (kind == Kind.CINDERPEARL) {
            return state.is(net.minecraft.tags.BlockTags.SAND);
        }
        return super.mayPlaceOn(state, level, pos);
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource random) {
        if (kind == Kind.CINDERPEARL && random.nextBoolean()) {
            double x = pos.getX() + 0.4D + random.nextDouble() * 0.2D;
            double y = pos.getY() + 0.6D + random.nextDouble() * 0.15D;
            double z = pos.getZ() + 0.4D + random.nextDouble() * 0.2D;
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.01D, 0.0D);
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
            }
        } else if (kind == Kind.SHIMMERLEAF && random.nextInt(3) == 0) {
            level.addParticle(
                    ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + 0.25D + random.nextDouble() * 0.6D,
                    pos.getZ() + random.nextDouble(),
                    0.0D, 0.0D, 0.0D);
        }
    }
}
