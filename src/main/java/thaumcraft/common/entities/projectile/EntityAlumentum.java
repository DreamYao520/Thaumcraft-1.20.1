package thaumcraft.common.entities.projectile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import thaumcraft.common.registry.ModEntities;
import thaumcraft.common.registry.ModItems;

public final class EntityAlumentum extends ThrowableItemProjectile {
    public static final float EXPLOSION_RADIUS = 1.66F;

    public EntityAlumentum(
            EntityType<? extends EntityAlumentum> type, Level level) {
        super(type, level);
    }

    public EntityAlumentum(Level level, LivingEntity owner) {
        super(ModEntities.ALUMENTUM.get(), owner, level);
    }

    public EntityAlumentum(Level level, double x, double y, double z) {
        super(ModEntities.ALUMENTUM.get(), x, y, z, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ALUMENTUM.get();
    }

    @Override
    protected float getGravity() {
        return 0.03F;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) return;
        for (int index = 0; index < 3; index++) {
            double spread = 0.12D;
            level().addParticle(ParticleTypes.WITCH,
                    getX() + random.nextGaussian() * spread,
                    getY() + random.nextGaussian() * spread,
                    getZ() + random.nextGaussian() * spread,
                    0, 0.01D, 0);
            level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                    getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) {
            level().explode(getOwner(), getX(), getY(), getZ(),
                    EXPLOSION_RADIUS, Level.ExplosionInteraction.MOB);
            discard();
        }
    }
}
