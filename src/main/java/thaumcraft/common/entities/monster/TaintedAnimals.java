package thaumcraft.common.entities.monster;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import thaumcraft.common.registry.ModEntities;
import thaumcraft.common.registry.ModItems;

public final class TaintedAnimals {
    private TaintedAnimals() {
    }

    private static void goals(Animal animal) {
        animal.goalSelector.addGoal(0, new FloatGoal(animal));
        animal.goalSelector.addGoal(
                2, new MeleeAttackGoal(animal, 1.2D, false));
        animal.targetSelector.addGoal(
                1, new NearestAttackableTargetGoal<>(
                        animal, Player.class, true));
    }

    private static boolean attack(Animal animal,
            net.minecraft.world.entity.Entity target) {
        float damage = (float) animal.getAttributeValue(
                Attributes.ATTACK_DAMAGE);
        return target.hurt(animal.damageSources().mobAttack(animal), damage);
    }

    private static void taintDrop(Animal animal) {
        if (animal.getRandom().nextBoolean()) {
            animal.spawnAtLocation(
                    new ItemStack(ModItems.TAINT_TENDRIL.get()));
        }
    }

    public static final class TaintedCow
            extends net.minecraft.world.entity.animal.Cow {
        public TaintedCow(EntityType<? extends TaintedCow> type, Level level) {
            super(type, level);
        }
        @Override protected void registerGoals() { goals(this); }
        @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity e) {
            return attack(this, e);
        }
        @Override protected void dropCustomDeathLoot(
                net.minecraft.world.damagesource.DamageSource s, int l, boolean h) {
            super.dropCustomDeathLoot(s, l, h); taintDrop(this);
        }
        @Override public net.minecraft.world.entity.animal.Cow getBreedOffspring(
                ServerLevel level,
                net.minecraft.world.entity.AgeableMob mate) {
            return ModEntities.TAINTED_COW.get().create(level);
        }
        public static AttributeSupplier.Builder createAttributes() {
            return net.minecraft.world.entity.animal.Cow.createAttributes()
                    .add(Attributes.ATTACK_DAMAGE, 4.0D);
        }
    }

    public static final class TaintedPig
            extends net.minecraft.world.entity.animal.Pig {
        public TaintedPig(EntityType<? extends TaintedPig> type, Level level) {
            super(type, level);
        }
        @Override protected void registerGoals() { goals(this); }
        @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity e) {
            return attack(this, e);
        }
        @Override protected void dropCustomDeathLoot(
                net.minecraft.world.damagesource.DamageSource s, int l, boolean h) {
            super.dropCustomDeathLoot(s, l, h); taintDrop(this);
        }
        @Override public net.minecraft.world.entity.animal.Pig getBreedOffspring(
                ServerLevel level,
                net.minecraft.world.entity.AgeableMob mate) {
            return ModEntities.TAINTED_PIG.get().create(level);
        }
        public static AttributeSupplier.Builder createAttributes() {
            return net.minecraft.world.entity.animal.Pig.createAttributes()
                    .add(Attributes.ATTACK_DAMAGE, 3.0D);
        }
    }

    public static final class TaintedSheep
            extends net.minecraft.world.entity.animal.Sheep {
        public TaintedSheep(EntityType<? extends TaintedSheep> type, Level level) {
            super(type, level);
        }
        @Override protected void registerGoals() { goals(this); }
        @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity e) {
            return attack(this, e);
        }
        @Override protected void dropCustomDeathLoot(
                net.minecraft.world.damagesource.DamageSource s, int l, boolean h) {
            super.dropCustomDeathLoot(s, l, h); taintDrop(this);
        }
        @Override public net.minecraft.world.entity.animal.Sheep getBreedOffspring(
                ServerLevel level,
                net.minecraft.world.entity.AgeableMob mate) {
            return ModEntities.TAINTED_SHEEP.get().create(level);
        }
        public static AttributeSupplier.Builder createAttributes() {
            return net.minecraft.world.entity.animal.Sheep.createAttributes()
                    .add(Attributes.ATTACK_DAMAGE, 3.0D);
        }
    }

    public static final class TaintedChicken
            extends net.minecraft.world.entity.animal.Chicken {
        public TaintedChicken(
                EntityType<? extends TaintedChicken> type, Level level) {
            super(type, level);
        }
        @Override protected void registerGoals() { goals(this); }
        @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity e) {
            return attack(this, e);
        }
        @Override protected void dropCustomDeathLoot(
                net.minecraft.world.damagesource.DamageSource s, int l, boolean h) {
            super.dropCustomDeathLoot(s, l, h); taintDrop(this);
        }
        @Override public net.minecraft.world.entity.animal.Chicken getBreedOffspring(
                ServerLevel level,
                net.minecraft.world.entity.AgeableMob mate) {
            return ModEntities.TAINTED_CHICKEN.get().create(level);
        }
        public static AttributeSupplier.Builder createAttributes() {
            return net.minecraft.world.entity.animal.Chicken.createAttributes()
                    .add(Attributes.ATTACK_DAMAGE, 2.0D);
        }
    }
}
