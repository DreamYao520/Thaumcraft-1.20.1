package thaumcraft.common.items;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import thaumcraft.common.registry.ModItems;

public final class ThaumiumArmorMaterial implements ArmorMaterial {
    public static final ThaumiumArmorMaterial INSTANCE =
            new ThaumiumArmorMaterial();
    private static final int DURABILITY_MULTIPLIER = 25;

    private ThaumiumArmorMaterial() {
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS -> 13;
            case LEGGINGS -> 15;
            case CHESTPLATE -> 16;
            case HELMET -> 11;
        } * DURABILITY_MULTIPLIER;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS, HELMET -> 2;
            case LEGGINGS -> 5;
            case CHESTPLATE -> 6;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return 25;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_IRON;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(ModItems.THAUMIUM_INGOT.get());
    }

    @Override
    public String getName() {
        return "thaumcraft:thaumium";
    }

    @Override
    public float getToughness() {
        return 0;
    }

    @Override
    public float getKnockbackResistance() {
        return 0;
    }
}
