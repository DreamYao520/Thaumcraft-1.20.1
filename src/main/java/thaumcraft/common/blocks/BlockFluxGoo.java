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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.common.registry.ModBlocks;
import thaumcraft.common.config.ThaumcraftConfig;
import thaumcraft.common.world.ModBiomes;
import thaumcraft.common.world.TaintSpread;
import thaumcraft.common.entities.monster.EntityThaumicSlime;
import thaumcraft.common.registry.ModEntities;

public final class BlockFluxGoo extends AbstractFluxBlock {
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 3, 16);

    public BlockFluxGoo(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level,
            BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void entityInside(
            BlockState state, Level level, BlockPos pos, Entity entity) {
        entity.makeStuckInBlock(state, new Vec3(0.5D, 0.1D, 0.5D));
        if (!level.isClientSide && entity instanceof LivingEntity living
                && living.tickCount % 20 == 0) {
            living.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    100, state.getValue(LEVEL) / 3, true, true));
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level,
            BlockPos pos, RandomSource random) {
        int concentration = state.getValue(LEVEL);
        BlockPos above = pos.above();
        if (concentration >= 2 && concentration < 6
                && level.isEmptyBlock(above)
                && random.nextInt(25) == 0) {
            level.removeBlock(pos, false);
            spawnThaumicSlime(level, pos, 1);
        } else if (concentration >= 6 && level.isEmptyBlock(above)) {
            if (random.nextInt(25) == 0) {
                level.removeBlock(pos, false);
                spawnThaumicSlime(level, pos, 2);
            } else if (ThaumcraftConfig.TAINT_FROM_FLUX.get()
                    && random.nextInt(50) == 0) {
                TaintSpread.setBiome(level, pos, ModBiomes.TAINT);
                level.setBlock(pos,
                        ModBlocks.TAINT_FIBRES.get()
                                .defaultBlockState(), 3);
            }
        } else if (random.nextInt(30) == 0) {
            if (concentration == 0) {
                level.removeBlock(pos, false);
            } else {
                level.setBlock(pos,
                        state.setValue(LEVEL, concentration - 1), 3);
                if (random.nextBoolean() && level.isEmptyBlock(above)) {
                    level.setBlock(above,
                            ModBlocks.FLUX_GAS.get().defaultBlockState(), 3);
                }
            }
        }
    }

    private static void spawnThaumicSlime(
            ServerLevel level, BlockPos pos, int size) {
        EntityThaumicSlime slime =
                ModEntities.THAUMIC_SLIME.get().create(level);
        if (slime == null) {
            return;
        }
        slime.setSize(size, true);
        slime.moveTo(
                pos.getX() + 0.5D, pos.getY(),
                pos.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(slime);
        level.playSound(
                null, pos,
                net.minecraft.sounds.SoundEvents.SLIME_SQUISH,
                net.minecraft.sounds.SoundSource.HOSTILE,
                1.0F, 1.0F);
    }
}
