package thaumcraft.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockFluxGas extends AbstractFluxBlock {
    public BlockFluxGas(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level,
            BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public void entityInside(
            BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof LivingEntity living)
                || living.tickCount % 10 != 0
                || living.hasEffect(MobEffects.CONFUSION)) {
            return;
        }
        int concentration = state.getValue(LEVEL);
        living.addEffect(new MobEffectInstance(
                MobEffects.CONFUSION, 80 + concentration * 20));
        if (concentration == 0) {
            level.removeBlock(pos, false);
        } else {
            level.setBlock(pos,
                    state.setValue(LEVEL, concentration - 1), 3);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level,
            BlockPos pos, RandomSource random) {
        int concentration = state.getValue(LEVEL);
        BlockPos above = pos.above();
        if (random.nextInt(4) == 0 && level.isEmptyBlock(above)) {
            level.setBlock(above,
                    defaultBlockState().setValue(
                            LEVEL, Math.max(0, concentration - 1)), 3);
            if (concentration == 0) level.removeBlock(pos, false);
            else level.setBlock(pos,
                    state.setValue(LEVEL, concentration - 1), 3);
        } else if (random.nextInt(8) == 0) {
            if (concentration == 0) level.removeBlock(pos, false);
            else level.setBlock(pos,
                    state.setValue(LEVEL, concentration - 1), 3);
        }
    }
}
