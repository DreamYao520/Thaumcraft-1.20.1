package thaumcraft.common.entities.projectile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import thaumcraft.common.registry.ModEntities;
import thaumcraft.common.registry.ModItems;

public final class EntityPrimalOrb extends ThrowableItemProjectile {
    public EntityPrimalOrb(EntityType<? extends EntityPrimalOrb> type,
            Level level) {
        super(type, level);
    }

    public EntityPrimalOrb(Level level, LivingEntity owner) {
        super(ModEntities.PRIMAL_ORB.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.FOCUS_PRIMAL.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.ENCHANT,
                    getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        hit.getEntity().hurt(
                damageSources().indirectMagic(this, getOwner()), 8.0F);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide) {
            level().explode(this, getX(), getY(), getZ(), 2.0F,
                    Level.ExplosionInteraction.NONE);
            discard();
        }
    }
}
