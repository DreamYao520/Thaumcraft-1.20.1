package thaumcraft.common.items.baubles;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * A Curios-backed replacement for the metadata variants of TC4's runic
 * rings, amulets, and girdles.
 */
public final class RunicBaubleItem extends Item implements ICurioItem {
    public enum Upgrade {
        NONE,
        CHARGED,
        REVITALIZING,
        KINETIC,
        EMERGENCY
    }

    private final String slot;
    private final int runicCharge;
    private final Upgrade upgrade;

    public RunicBaubleItem(
            String slot, int runicCharge, Upgrade upgrade, Rarity rarity) {
        super(new Item.Properties().stacksTo(1).rarity(rarity));
        this.slot = slot;
        this.runicCharge = runicCharge;
        this.upgrade = upgrade;
    }

    public int getRunicCharge() {
        return runicCharge;
    }

    public Upgrade getUpgrade() {
        return upgrade;
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return slot.equals(slotContext.identifier());
    }

    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.translatable(
                        "tooltip.thaumcraft.runic_charge", runicCharge)
                .withStyle(ChatFormatting.DARK_PURPLE));
        if (upgrade != Upgrade.NONE) {
            tooltip.add(Component.translatable(
                            "tooltip.thaumcraft.runic_upgrade."
                                    + upgrade.name().toLowerCase(
                                            java.util.Locale.ROOT))
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
