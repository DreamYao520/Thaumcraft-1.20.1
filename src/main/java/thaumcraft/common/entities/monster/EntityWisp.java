package thaumcraft.common.entities.monster;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.items.ItemWispEssence;
import thaumcraft.common.registry.ModItems;
import thaumcraft.common.world.ModBiomes;

public final class EntityWisp extends Vex
        implements net.minecraft.world.entity.projectile.ItemSupplier {
    private static final EntityDataAccessor<String> TYPE =
            SynchedEntityData.defineId(
                    EntityWisp.class, EntityDataSerializers.STRING);
    private int zapCooldown;

    public EntityWisp(EntityType<? extends Vex> type, Level level) {
        super(type, level);
        xpReward = 5;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TYPE, Aspect.AIR.getTag());
    }

    public Aspect getAspect() {
        Aspect aspect = Aspect.getAspect(entityData.get(TYPE));
        return aspect == null ? Aspect.AIR : aspect;
    }

    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        var result = super.finalizeSpawn(
                level, difficulty, reason, data, tag);
        var choices = level.getBiome(blockPosition()).is(ModBiomes.EERIE)
                ? ListHolder.SINISTER : Aspect.getPrimalAspects();
        entityData.set(TYPE,
                choices.get(random.nextInt(choices.size())).getTag());
        return result;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && getTarget() != null
                && distanceToSqr(getTarget()) < 256.0D
                && hasLineOfSight(getTarget())
                && --zapCooldown <= 0) {
            zapCooldown = 40 + random.nextInt(20);
            getTarget().hurt(
                    damageSources().indirectMagic(this, this), 4.0F);
        }
    }

    @Override
    public ItemStack getItem() {
        return ItemWispEssence.create(
                ModItems.WISP_ESSENCE.get(), getAspect());
    }

    @Override
    protected void dropCustomDeathLoot(
            net.minecraft.world.damagesource.DamageSource source,
            int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(getItem());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Type", entityData.get(TYPE));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Type")) {
            entityData.set(TYPE, tag.getString("Type"));
        }
    }

    private static final class ListHolder {
        private static final java.util.List<Aspect> SINISTER =
                java.util.List.of(
                        Aspect.DARKNESS, Aspect.UNDEAD, Aspect.ENTROPY,
                        Aspect.ELDRITCH, Aspect.POISON, Aspect.DEATH);
    }
}
