package thaumcraft.common.items;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

public final class GogglesItem extends ArmorItem {
    public GogglesItem() {
        super(Material.INSTANCE, Type.HELMET,
                new Item.Properties().stacksTo(1)
                        .rarity(Rarity.UNCOMMON));
    }

    @Override
    public void inventoryTick(
            ItemStack stack, Level level, Entity entity,
            int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!(entity instanceof Player player)
                || player.getItemBySlot(EquipmentSlot.HEAD) != stack
                || level.isClientSide || player.tickCount % 20 != 0) {
            return;
        }
        player.addEffect(new MobEffectInstance(
                MobEffects.NIGHT_VISION, 240, 0, true, false));
        level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(16.0D),
                target -> target != player && target.isInvisible())
                .forEach(target -> target.addEffect(
                        new MobEffectInstance(
                                MobEffects.GLOWING, 40, 0,
                                true, false)));
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level,
            List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
                "tooltip.thaumcraft.goggles")
                .withStyle(ChatFormatting.DARK_PURPLE));
    }

    private enum Material implements ArmorMaterial {
        INSTANCE;
        @Override public int getDurabilityForType(Type type) { return 112; }
        @Override public int getDefenseForType(Type type) { return 1; }
        @Override public int getEnchantmentValue() { return 20; }
        @Override public net.minecraft.sounds.SoundEvent getEquipSound() {
            return net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER;
        }
        @Override public Ingredient getRepairIngredient() {
            return Ingredient.of(
                    thaumcraft.common.registry.ModItems
                            .ENCHANTED_FABRIC.get());
        }
        @Override public String getName() { return "thaumcraft:goggles"; }
        @Override public float getToughness() { return 0; }
        @Override public float getKnockbackResistance() { return 0; }
    }
}
