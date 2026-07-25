package thaumcraft.common.items;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class TaintedResourceItem extends Item {
    public TaintedResourceItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level,
            Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level.isClientSide
                || !(entity instanceof LivingEntity living)
                || living.getMobType() == MobType.UNDEAD
                || living.hasEffect(MobEffects.CONFUSION)
                || level.random.nextInt(4321) > stack.getCount()) {
            return;
        }
        living.addEffect(new MobEffectInstance(
                MobEffects.CONFUSION, 120, 0, false, true));
        stack.shrink(1);
    }
}
