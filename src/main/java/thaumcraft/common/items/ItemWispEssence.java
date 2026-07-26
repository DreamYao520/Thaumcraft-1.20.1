package thaumcraft.common.items;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import thaumcraft.api.aspects.Aspect;

public final class ItemWispEssence extends Item {
    private static final String TAG_ASPECT = "aspect";

    public ItemWispEssence() {
        super(new Item.Properties());
    }

    public static ItemStack create(Item item, Aspect aspect) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTag().putString(TAG_ASPECT, aspect.getTag());
        return stack;
    }

    public static Aspect getAspect(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? null
                : Aspect.getAspect(tag.getString(TAG_ASPECT));
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level,
            List<Component> tooltip, TooltipFlag flag) {
        Aspect aspect = getAspect(stack);
        if (aspect != null) {
            tooltip.add(Component.translatable(aspect.getTranslationKey())
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
    }
}
