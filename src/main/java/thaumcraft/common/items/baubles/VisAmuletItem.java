package thaumcraft.common.items.baubles;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.items.wands.ItemWandCasting;
import thaumcraft.common.tiles.TileNode;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class VisAmuletItem extends Item implements ICurioItem {
    private static final int CAPACITY = 2500;

    public VisAmuletItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    public static int getVis(ItemStack stack, Aspect aspect) {
        return stack.hasTag() ? Math.max(
                0, stack.getTag().getInt(aspect.getTag())) : 0;
    }

    private static void setVis(
            ItemStack stack, Aspect aspect, int amount) {
        stack.getOrCreateTag().putInt(
                aspect.getTag(), Math.max(0, Math.min(CAPACITY, amount)));
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return "necklace".equals(context.identifier());
    }

    @Override
    public void curioTick(SlotContext context, ItemStack amulet) {
        LivingEntity wearer = context.entity();
        Level level = wearer.level();
        if (level.isClientSide) return;
        if (wearer.tickCount % 5 == 0) {
            ItemStack wand = wearer.getMainHandItem();
            if (ItemWandCasting.isWand(wand)) {
                for (Aspect aspect : Aspect.getPrimalAspects()) {
                    int stored = getVis(amulet, aspect);
                    int offered = Math.min(5, stored);
                    int leftover = ItemWandCasting.addVis(
                            wand, aspect, offered, true);
                    setVis(amulet, aspect,
                            stored - (offered - leftover));
                }
            }
        }
        if (wearer.tickCount % 20 != 0) return;
        BlockPos origin = wearer.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-8, -8, -8),
                origin.offset(8, 8, 8))) {
            if (!(level.getBlockEntity(pos) instanceof TileNode node)) {
                continue;
            }
            for (Aspect aspect : Aspect.getPrimalAspects()) {
                int room = CAPACITY - getVis(amulet, aspect);
                int drained = node.drainVis(aspect, Math.min(25, room));
                if (drained > 0) {
                    setVis(amulet, aspect,
                            getVis(amulet, aspect) + drained);
                }
            }
            break;
        }
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level,
            List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
                "tooltip.thaumcraft.vis_amulet.capacity", 25)
                .withStyle(ChatFormatting.AQUA));
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            int amount = getVis(stack, aspect);
            if (amount > 0) {
                tooltip.add(Component.translatable(
                        aspect.getTranslationKey()).append(": ")
                        .append(String.format(
                                java.util.Locale.ROOT, "%.2f",
                                amount / 100.0D))
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
