package thaumcraft.common.items;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;

/**
 * Behaviour-preserving adapters for TC4 void-metal gear: uncommon tools and
 * armour slowly mend themselves, and void tools inflict the old Wither hit.
 */
public final class VoidEquipment {
    private VoidEquipment() {
    }

    private static Item.Properties properties() {
        return new Item.Properties().rarity(Rarity.UNCOMMON);
    }

    private static void mend(
            ItemStack stack, Level level, Entity holder) {
        if (!level.isClientSide && stack.isDamaged()
                && holder.tickCount % 20 == 0) {
            stack.setDamageValue(
                    Math.max(0, stack.getDamageValue() - 1));
        }
    }

    private static boolean voidHit(
            ItemStack stack, LivingEntity target,
            LivingEntity attacker) {
        if (!target.level().isClientSide) {
            target.addEffect(new MobEffectInstance(
                    MobEffects.WITHER, 60, 0), attacker);
        }
        return true;
    }

    public static final class Sword extends SwordItem {
        public Sword() { super(ModTiers.VOID, 3, -2.4F, properties()); }
        @Override public boolean hurtEnemy(
                ItemStack s, LivingEntity t, LivingEntity a) {
            voidHit(s, t, a); return super.hurtEnemy(s, t, a);
        }
        @Override public void inventoryTick(
                ItemStack s, Level l, Entity e, int slot, boolean selected) {
            super.inventoryTick(s, l, e, slot, selected); mend(s, l, e);
        }
    }

    public static final class Pickaxe extends PickaxeItem {
        public Pickaxe() { super(ModTiers.VOID, 1, -2.8F, properties()); }
        @Override public boolean hurtEnemy(
                ItemStack s, LivingEntity t, LivingEntity a) {
            voidHit(s, t, a); return super.hurtEnemy(s, t, a);
        }
        @Override public void inventoryTick(
                ItemStack s, Level l, Entity e, int slot, boolean selected) {
            super.inventoryTick(s, l, e, slot, selected); mend(s, l, e);
        }
    }

    public static final class Axe extends AxeItem {
        public Axe() { super(ModTiers.VOID, 5.0F, -3.0F, properties()); }
        @Override public boolean hurtEnemy(
                ItemStack s, LivingEntity t, LivingEntity a) {
            voidHit(s, t, a); return super.hurtEnemy(s, t, a);
        }
        @Override public void inventoryTick(
                ItemStack s, Level l, Entity e, int slot, boolean selected) {
            super.inventoryTick(s, l, e, slot, selected); mend(s, l, e);
        }
    }

    public static final class Shovel extends ShovelItem {
        public Shovel() { super(ModTiers.VOID, 1.5F, -3.0F, properties()); }
        @Override public boolean hurtEnemy(
                ItemStack s, LivingEntity t, LivingEntity a) {
            voidHit(s, t, a); return super.hurtEnemy(s, t, a);
        }
        @Override public void inventoryTick(
                ItemStack s, Level l, Entity e, int slot, boolean selected) {
            super.inventoryTick(s, l, e, slot, selected); mend(s, l, e);
        }
    }

    public static final class Hoe extends HoeItem {
        public Hoe() { super(ModTiers.VOID, -3, 0.0F, properties()); }
        @Override public boolean hurtEnemy(
                ItemStack s, LivingEntity t, LivingEntity a) {
            voidHit(s, t, a); return super.hurtEnemy(s, t, a);
        }
        @Override public void inventoryTick(
                ItemStack s, Level l, Entity e, int slot, boolean selected) {
            super.inventoryTick(s, l, e, slot, selected); mend(s, l, e);
        }
    }

    public static final class Armor extends ArmorItem {
        public Armor(Type type) {
            super(VoidArmorMaterial.INSTANCE, type, properties());
        }
        @Override public void inventoryTick(
                ItemStack s, Level l, Entity e, int slot, boolean selected) {
            super.inventoryTick(s, l, e, slot, selected); mend(s, l, e);
        }
    }
}
