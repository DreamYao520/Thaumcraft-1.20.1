package thaumcraft.common.items;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;

public final class TravellerBootsItem extends ArmorItem {
    public TravellerBootsItem() {
        super(ThaumiumArmorMaterial.INSTANCE, Type.BOOTS,
                new Item.Properties().durability(350).rarity(Rarity.RARE));
    }

    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (player.getDeltaMovement().horizontalDistanceSqr() > 0.001D) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SPEED, 10, 0, true, false, false));
        }
        player.addEffect(new MobEffectInstance(
                MobEffects.JUMP, 10, 0, true, false, false));
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity,
            EquipmentSlot slot, String type) {
        return "thaumcraft:textures/models/bootstraveler.png";
    }
}
