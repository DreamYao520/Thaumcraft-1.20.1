package thaumcraft.common.items;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import thaumcraft.common.registry.ModItems;

public final class ModTiers {
    public static final Tier THAUMIUM = new ForgeTier(
            3, 500, 7.0F, 2.5F, 18,
            BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(ModItems.THAUMIUM_INGOT.get()));
    public static final Tier ELEMENTAL = new ForgeTier(
            4, 1561, 10.0F, 4.0F, 22,
            BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(ModItems.THAUMIUM_INGOT.get()));

    private ModTiers() {
    }
}
