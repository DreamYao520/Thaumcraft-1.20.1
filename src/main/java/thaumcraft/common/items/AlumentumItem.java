package thaumcraft.common.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class AlumentumItem extends Item {
    public AlumentumItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getBurnTime(ItemStack stack, net.minecraft.world.item.crafting.RecipeType<?> type) {
        return 6400;
    }
}
