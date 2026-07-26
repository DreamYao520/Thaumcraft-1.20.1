package thaumcraft.common.items.wands;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * The legacy pouch's eighteen focus slots and "Inventory"/"Slot" NBT layout.
 * Modern interaction is deliberately controller-friendly: use with a focus in
 * the other hand to store it, or sneak-use to retrieve the last stored focus.
 */
public final class ItemFocusPouch extends Item {
    public static final int SIZE = 18;
    private static final String TAG_INVENTORY = "Inventory";

    public ItemFocusPouch() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    public static List<ItemStack> getInventory(ItemStack pouch) {
        List<ItemStack> contents = new ArrayList<>(SIZE);
        for (int i = 0; i < SIZE; i++) contents.add(ItemStack.EMPTY);
        CompoundTag root = pouch.getTag();
        if (root == null) return contents;
        ListTag list = root.getList(TAG_INVENTORY, Tag.TAG_COMPOUND);
        for (Tag value : list) {
            CompoundTag entry = (CompoundTag) value;
            int slot = entry.getByte("Slot") & 255;
            if (slot < SIZE) contents.set(slot, ItemStack.of(entry));
        }
        return contents;
    }

    public static void setInventory(
            ItemStack pouch, List<ItemStack> contents) {
        ListTag list = new ListTag();
        for (int slot = 0; slot < Math.min(SIZE, contents.size()); slot++) {
            ItemStack stack = contents.get(slot);
            if (stack.isEmpty()) continue;
            CompoundTag entry = new CompoundTag();
            entry.putByte("Slot", (byte) slot);
            stack.save(entry);
            list.add(entry);
        }
        pouch.getOrCreateTag().put(TAG_INVENTORY, list);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack pouch = player.getItemInHand(hand);
        InteractionHand other = hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack held = player.getItemInHand(other);
        List<ItemStack> contents = getInventory(pouch);
        if (held.getItem() instanceof ItemFocus) {
            int empty = contents.indexOf(ItemStack.EMPTY);
            if (empty < 0) return InteractionResultHolder.fail(pouch);
            if (!level.isClientSide) {
                contents.set(empty, held.copyWithCount(1));
                setInventory(pouch, contents);
                held.shrink(1);
            }
            return InteractionResultHolder.sidedSuccess(
                    pouch, level.isClientSide);
        }
        if (player.isShiftKeyDown()) {
            for (int slot = SIZE - 1; slot >= 0; slot--) {
                ItemStack focus = contents.get(slot);
                if (focus.isEmpty()) continue;
                if (!level.isClientSide) {
                    contents.set(slot, ItemStack.EMPTY);
                    setInventory(pouch, contents);
                    if (!player.addItem(focus)) player.drop(focus, false);
                }
                return InteractionResultHolder.sidedSuccess(
                        pouch, level.isClientSide);
            }
        }
        return InteractionResultHolder.pass(pouch);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level,
            List<Component> tooltip, TooltipFlag flag) {
        List<ItemStack> contents = getInventory(stack);
        long used = contents.stream().filter(s -> !s.isEmpty()).count();
        tooltip.add(Component.translatable(
                "tooltip.thaumcraft.focus_pouch", used, SIZE)
                .withStyle(ChatFormatting.DARK_PURPLE));
        contents.stream().filter(s -> !s.isEmpty()).limit(5)
                .forEach(focus -> tooltip.add(
                        focus.getHoverName().copy()
                                .withStyle(ChatFormatting.GRAY)));
    }
}
