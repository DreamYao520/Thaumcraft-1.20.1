package thaumcraft.common.entities.monster;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import thaumcraft.common.registry.ModEntities;
import thaumcraft.common.registry.ModItems;

public final class EntityThaumicSlime extends Slime {
    private int spitCooldown = 100;

    public EntityThaumicSlime(
            EntityType<? extends Slime> type, Level level) {
        super(type, level);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || getSize() <= 3 || --spitCooldown > 0) {
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || distanceToSqr(target) <= 16.0D) {
            return;
        }
        spitCooldown = 100;
        EntityThaumicSlime spit = ModEntities.THAUMIC_SLIME.get()
                .create((ServerLevel) level());
        if (spit != null) {
            spit.setSize(1, true);
            spit.moveTo(getX(), getY(0.5D), getZ(),
                    getYRot(), getXRot());
            Vec3 motion = target.getEyePosition()
                    .subtract(spit.position()).normalize().scale(1.1D);
            spit.setDeltaMovement(motion.x, motion.y + 0.15D, motion.z);
            level().addFreshEntity(spit);
            setSize(Math.max(1, getSize() - 1), true);
        }
    }

    @Override
    protected void dropCustomDeathLoot(
            net.minecraft.world.damagesource.DamageSource source,
            int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (getSize() < 3 && random.nextInt(3) == 0) {
            spawnAtLocation(new ItemStack(ModItems.TAINT_SLIME.get()));
        }
    }
}
