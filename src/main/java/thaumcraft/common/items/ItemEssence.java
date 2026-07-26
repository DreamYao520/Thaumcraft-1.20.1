package thaumcraft.common.items;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.registry.ModItems;

/** One TC4 essentia phial: empty, or eight units of a single aspect. */
public final class ItemEssence extends Item {
    public static final int PHIAL_AMOUNT = 8;

    public ItemEssence(Properties properties) {
        super(properties.stacksTo(16));
    }

    public static ItemStack create(Aspect aspect, int amount) {
        ItemStack stack = new ItemStack(ModItems.ESSENTIA_PHIAL.get());
        if (aspect != null && amount > 0) {
            stack.getOrCreateTag().putString("Aspect", aspect.getTag());
            stack.getOrCreateTag().putInt("Amount", Math.min(PHIAL_AMOUNT, amount));
        }
        return stack;
    }

    public static Aspect getAspect(ItemStack stack) {
        return stack.hasTag() ? Aspect.getAspect(stack.getTag().getString("Aspect")) : null;
    }

    public static int getAmount(ItemStack stack) {
        return getAspect(stack) == null ? 0
                : Math.max(0, Math.min(PHIAL_AMOUNT, stack.getTag().getInt("Amount")));
    }

    public static boolean isEmpty(ItemStack stack) {
        return stack.getItem() instanceof ItemEssence && getAmount(stack) == 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level,
            List<Component> tooltip, TooltipFlag flag) {
        Aspect aspect = getAspect(stack);
        if (aspect == null) {
            tooltip.add(Component.translatable("tooltip.thaumcraft.essence.empty")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable(aspect.getTranslationKey())
                    .append(" x" + getAmount(stack))
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
    }
}
