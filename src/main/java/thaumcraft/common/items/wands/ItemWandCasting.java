package thaumcraft.common.items.wands;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.tiles.TileNode;

/**
 * Iron-capped wooden wand. Vis values retain TC4's hundredths-of-a-point NBT
 * representation and use the primal aspect tag itself as the NBT key.
 */
public final class ItemWandCasting extends Item {
    public static final String TAG_ROD = "rod";
    public static final String TAG_CAP = "cap";
    public static final String TAG_FOCUS = "focus";
    public static final int CAPACITY = 2500;

    public ItemWandCasting(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static int getVis(ItemStack stack, Aspect aspect) {
        return WandVisStorage.get(stack.getTag(), aspect);
    }

    public static void setVis(ItemStack stack, Aspect aspect, int amount) {
        WandVisStorage.set(
                stack.getOrCreateTag(), aspect, amount, CAPACITY);
    }

    public static int addVis(
            ItemStack stack, Aspect aspect, int amount, boolean apply) {
        return WandVisStorage.add(
                stack.getOrCreateTag(), aspect, amount, CAPACITY, apply);
    }

    public static boolean consumeAllVis(
            ItemStack stack, AspectList cost, boolean apply) {
        return WandVisStorage.consume(
                stack.getOrCreateTag(), cost, 100, apply);
    }

    public static boolean consumeVisUnits(
            ItemStack stack,
            Aspect first,
            Aspect second,
            int amount,
            boolean apply) {
        if (!isWand(stack) || first == null || second == null || amount < 0) {
            return false;
        }
        AspectList cost = new AspectList()
                .add(first, amount)
                .add(second, amount);
        return WandVisStorage.consume(
                stack.getOrCreateTag(), cost, 1, apply);
    }

    public static boolean isWand(ItemStack stack) {
        return stack.getItem() instanceof ItemWandCasting;
    }

    public static ItemStack getFocusItem(ItemStack wand) {
        if (!wand.hasTag() || !wand.getTag().contains(
                TAG_FOCUS, net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            return ItemStack.EMPTY;
        }
        return ItemStack.of(wand.getTag().getCompound(TAG_FOCUS));
    }

    public static void setFocus(ItemStack wand, ItemStack focus) {
        if (focus == null || focus.isEmpty()) {
            if (wand.hasTag()) {
                wand.getTag().remove(TAG_FOCUS);
            }
            return;
        }
        wand.getOrCreateTag().put(TAG_FOCUS, focus.save(
                new net.minecraft.nbt.CompoundTag()));
    }

    public static ItemFocus getFocus(ItemStack wand) {
        ItemStack stack = getFocusItem(wand);
        return stack.getItem() instanceof ItemFocus focus ? focus : null;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().getBlockEntity(context.getClickedPos())
                instanceof TileNode node) {
            if (!context.getLevel().isClientSide) {
                node.transferVisTo(context.getItemInHand(), context.getPlayer());
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        ItemFocus focus = getFocus(context.getItemInHand());
        if (focus != null) {
            return FocusCasting.castOnBlock(
                    focus, context.getItemInHand(), context);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, net.minecraft.world.entity.player.Player player,
            InteractionHand hand) {
        ItemStack wand = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && !getFocusItem(wand).isEmpty()) {
            if (!level.isClientSide) {
                ItemStack removed = getFocusItem(wand);
                setFocus(wand, ItemStack.EMPTY);
                if (!player.getInventory().add(removed)) {
                    player.drop(removed, false);
                }
            }
            return InteractionResultHolder.sidedSuccess(
                    wand, level.isClientSide);
        }
        ItemFocus focus = getFocus(wand);
        if (focus == null) {
            return InteractionResultHolder.pass(wand);
        }
        if (focus.getKind().continuous()) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(wand);
        }
        return FocusCasting.castInAir(focus, wand, level, player, hand)
                ? InteractionResultHolder.sidedSuccess(wand, level.isClientSide)
                : InteractionResultHolder.fail(wand);
    }

    @Override
    public void onUseTick(
            Level level, LivingEntity living,
            ItemStack wand, int remaining) {
        if (living instanceof net.minecraft.world.entity.player.Player player) {
            ItemFocus focus = getFocus(wand);
            if (focus != null && focus.getKind().continuous()) {
                FocusCasting.castContinuous(
                        focus, wand, level, player, remaining);
            }
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.translatable(
                "tooltip.thaumcraft.wand.components", "wood", "iron")
                .withStyle(ChatFormatting.DARK_PURPLE));
        ItemStack focus = getFocusItem(stack);
        if (!focus.isEmpty()) {
            tooltip.add(Component.translatable(
                    "tooltip.thaumcraft.wand.focus", focus.getHoverName())
                    .withStyle(ChatFormatting.GOLD));
        }
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            tooltip.add(Component.translatable(aspect.getTranslationKey())
                    .append(": ")
                    .append(String.format(
                            java.util.Locale.ROOT,
                            "%.2f / %.2f",
                            getVis(stack, aspect) / 100.0D,
                            CAPACITY / 100.0D))
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
