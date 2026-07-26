package thaumcraft.common.items.golems;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import thaumcraft.common.entities.construct.EntityThaumcraftGolem;
import thaumcraft.common.registry.ModEntities;

public final class ItemGolemPlacer extends Item {
    private final GolemMaterial material;

    public ItemGolemPlacer(GolemMaterial material) {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
        this.material = material;
    }

    public GolemMaterial getMaterial() {
        return material;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!level.isClientSide) {
            EntityThaumcraftGolem golem =
                    ModEntities.GOLEM.get().create(level);
            if (golem == null) return InteractionResult.FAIL;
            var pos = context.getClickedPos()
                    .relative(context.getClickedFace());
            golem.moveTo(pos.getX() + 0.5D, pos.getY(),
                    pos.getZ() + 0.5D,
                    player.getYRot(), 0.0F);
            golem.setMaterial(material);
            golem.setOwner(player);
            if (context.getItemInHand().hasCustomHoverName()) {
                golem.setCustomName(
                        context.getItemInHand().getHoverName());
            }
            level.addFreshEntity(golem);
            if (!player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level,
            List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
                "tooltip.thaumcraft.golem_stats",
                material.health(), material.carry(),
                material.strength(), material.armor())
                .withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable(
                "tooltip.thaumcraft.golem_pickup")
                .withStyle(ChatFormatting.GRAY));
    }
}
