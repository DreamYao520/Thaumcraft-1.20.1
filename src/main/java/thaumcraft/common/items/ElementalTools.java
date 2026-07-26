package thaumcraft.common.items;

import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class ElementalTools {
    private ElementalTools() {
    }

    public static final class Axe extends AxeItem {
        public Axe() {
            super(ModTiers.ELEMENTAL, 8.0F, -3.0F,
                    new Item.Properties().rarity(Rarity.RARE));
        }
        @Override public void inventoryTick(ItemStack stack, Level level,
                Entity entity, int slot, boolean selected) {
            if (!selected || !(entity instanceof Player player)) return;
            for (ItemEntity item : level.getEntitiesOfClass(
                    ItemEntity.class, player.getBoundingBox().inflate(10))) {
                var delta = player.position().add(0, 0.6, 0)
                        .subtract(item.position());
                if (delta.lengthSqr() > 0.2) {
                    item.setDeltaMovement(item.getDeltaMovement()
                            .add(delta.normalize().scale(0.08)));
                    item.hasImpulse = true;
                }
            }
        }
    }

    public static final class Pickaxe extends PickaxeItem {
        public Pickaxe() {
            super(ModTiers.ELEMENTAL, 1, -2.8F,
                    new Item.Properties().rarity(Rarity.RARE));
        }
        @Override public boolean hurtEnemy(ItemStack stack,
                LivingEntity target, LivingEntity attacker) {
            target.setSecondsOnFire(2);
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    public static final class Sword extends SwordItem {
        public Sword() {
            super(ModTiers.ELEMENTAL, 3, -2.4F,
                    new Item.Properties().rarity(Rarity.RARE));
        }
        @Override public boolean hurtEnemy(ItemStack stack,
                LivingEntity target, LivingEntity attacker) {
            if (!attacker.level().isClientSide) {
                for (LivingEntity nearby : attacker.level().getEntitiesOfClass(
                        LivingEntity.class, target.getBoundingBox().inflate(1.5),
                        candidate -> candidate != attacker && candidate != target
                                && !candidate.isAlliedTo(attacker))) {
                    nearby.hurt(attacker.damageSources().mobAttack(attacker), 3.0F);
                    nearby.knockback(0.5,
                            attacker.getX() - nearby.getX(),
                            attacker.getZ() - nearby.getZ());
                }
            }
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    public static final class Shovel extends ShovelItem {
        public Shovel() {
            super(ModTiers.ELEMENTAL, 1.5F, -3.0F,
                    new Item.Properties().rarity(Rarity.RARE));
        }
        @Override public InteractionResult useOn(UseOnContext context) {
            InteractionResult result = super.useOn(context);
            if (result.consumesAction() || context.getPlayer() == null
                    || context.getPlayer().isShiftKeyDown()) return result;
            Level level = context.getLevel();
            BlockPos origin = context.getClickedPos();
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                BlockPos target = origin.offset(x, 0, z);
                if (target.equals(origin)) continue;
                var state = level.getBlockState(target);
                var flattened = state.getToolModifiedState(
                        context, net.minecraftforge.common.ToolActions.SHOVEL_FLATTEN, false);
                if (flattened != null && level.isEmptyBlock(target.above())) {
                    level.setBlock(target, flattened, 11);
                    context.getItemInHand().hurtAndBreak(1, context.getPlayer(),
                            player -> player.broadcastBreakEvent(context.getHand()));
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    public static final class Hoe extends HoeItem {
        public Hoe() {
            super(ModTiers.ELEMENTAL, -3, 0.0F,
                    new Item.Properties().rarity(Rarity.RARE));
        }
        @Override public InteractionResult useOn(UseOnContext context) {
            InteractionResult result = super.useOn(context);
            if (context.getPlayer() == null || context.getPlayer().isShiftKeyDown()) {
                return result;
            }
            Level level = context.getLevel();
            BlockPos origin = context.getClickedPos();
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                BlockPos target = origin.offset(x, 0, z);
                if (target.equals(origin)) continue;
                var state = level.getBlockState(target);
                var tilled = state.getToolModifiedState(
                        context, net.minecraftforge.common.ToolActions.HOE_TILL, false);
                if (tilled != null && level.isEmptyBlock(target.above())) {
                    level.setBlock(target, tilled, 11);
                    context.getItemInHand().hurtAndBreak(1, context.getPlayer(),
                            player -> player.broadcastBreakEvent(context.getHand()));
                }
            }
            return result.consumesAction() ? result
                    : InteractionResult.sidedSuccess(level.isClientSide);
        }
    }
}
