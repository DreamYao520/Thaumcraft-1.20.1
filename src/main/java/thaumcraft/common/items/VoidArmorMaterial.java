package thaumcraft.common.items;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import thaumcraft.common.registry.ModItems;

public final class VoidArmorMaterial implements ArmorMaterial {
    public static final VoidArmorMaterial INSTANCE = new VoidArmorMaterial();

    private VoidArmorMaterial() {
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS -> 13;
            case LEGGINGS -> 15;
            case CHESTPLATE -> 16;
            case HELMET -> 11;
        } * 10;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS, HELMET -> 3;
            case LEGGINGS -> 6;
            case CHESTPLATE -> 7;
        };
    }

    @Override public int getEnchantmentValue() { return 10; }
    @Override public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_IRON;
    }
    @Override public Ingredient getRepairIngredient() {
        return Ingredient.of(ModItems.VOID_INGOT.get());
    }
    @Override public String getName() { return "thaumcraft:void"; }
    @Override public float getToughness() { return 0.0F; }
    @Override public float getKnockbackResistance() { return 0.0F; }
}
