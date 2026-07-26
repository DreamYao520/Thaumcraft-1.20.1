package thaumcraft.common.entities.construct;

import java.util.Comparator;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import thaumcraft.common.items.golems.GolemMaterial;
import thaumcraft.common.registry.ModItems;

public final class EntityThaumcraftGolem extends IronGolem {
    private static final EntityDataAccessor<Integer> GOLEM_TYPE =
            SynchedEntityData.defineId(
                    EntityThaumcraftGolem.class,
                    EntityDataSerializers.INT);
    private UUID owner;

    public EntityThaumcraftGolem(
            EntityType<? extends IronGolem> type, Level level) {
        super(type, level);
        setPlayerCreated(true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(GOLEM_TYPE, GolemMaterial.STRAW.ordinal());
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(3, new FollowOwnerGoal(this));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(7,
                new LookAtPlayerGoal(this, Player.class, 8.0F));
        targetSelector.addGoal(2,
                new NearestAttackableTargetGoal<>(
                        this, Monster.class, 10, true, false,
                        target -> !(target instanceof net.minecraft.world.entity.monster.Creeper)));
    }

    public GolemMaterial getMaterial() {
        return GolemMaterial.byId(entityData.get(GOLEM_TYPE));
    }

    public void setMaterial(GolemMaterial material) {
        entityData.set(GOLEM_TYPE, material.ordinal());
        getAttribute(Attributes.MAX_HEALTH)
                .setBaseValue(material.health());
        getAttribute(Attributes.MOVEMENT_SPEED)
                .setBaseValue(material.speed());
        getAttribute(Attributes.ATTACK_DAMAGE)
                .setBaseValue(2.0D + material.strength() * 2.0D);
        getAttribute(Attributes.ARMOR)
                .setBaseValue(material.armor());
        setHealth(getMaxHealth());
    }

    public void setOwner(Player player) {
        owner = player.getUUID();
    }

    public Player getOwnerPlayer() {
        if (owner == null || !(level() instanceof ServerLevel server)) {
            return null;
        }
        return server.getPlayerByUUID(owner);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || tickCount % 10 != 0) return;
        Player player = getOwnerPlayer();
        if (player == null || distanceToSqr(player) > 256.0D) return;
        level().getEntitiesOfClass(
                ItemEntity.class, getBoundingBox().inflate(3.0D),
                item -> item.isAlive() && !item.getItem().isEmpty())
                .stream().sorted(Comparator.comparingDouble(
                        this::distanceToSqr))
                .limit(getMaterial().carry())
                .forEach(item -> {
                    ItemStack carried = item.getItem();
                    ItemStack copy = carried.copy();
                    if (player.getInventory().add(copy)) {
                        item.discard();
                    } else {
                        item.setItem(copy);
                    }
                });
    }

    @Override
    protected InteractionResult mobInteract(
            Player player, InteractionHand hand) {
        if (!level().isClientSide && player.isShiftKeyDown()
                && owner != null && owner.equals(player.getUUID())) {
            ItemStack placer = new ItemStack(
                    ModItems.golemPlacer(getMaterial()).get());
            if (hasCustomName()) placer.setHoverName(getCustomName());
            if (!player.addItem(placer)) player.drop(placer, false);
            discard();
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean fireImmune() {
        return getMaterial().fireResistant() || super.fireImmune();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("GolemType", (byte) getMaterial().ordinal());
        if (owner != null) tag.putUUID("Owner", owner);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setMaterial(GolemMaterial.byId(tag.getByte("GolemType")));
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
    }

    private static final class FollowOwnerGoal extends Goal {
        private final EntityThaumcraftGolem golem;
        private Player owner;

        private FollowOwnerGoal(EntityThaumcraftGolem golem) {
            this.golem = golem;
        }

        @Override
        public boolean canUse() {
            owner = golem.getOwnerPlayer();
            return owner != null && golem.distanceToSqr(owner) > 36.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return owner != null && owner.isAlive()
                    && golem.distanceToSqr(owner) > 9.0D;
        }

        @Override
        public void tick() {
            golem.getNavigation().moveTo(owner, 1.0D);
        }
    }
}
