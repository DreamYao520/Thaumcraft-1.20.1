package thaumcraft.common.container;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import thaumcraft.common.registry.*;

public final class ResearchTableMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;

    public ResearchTableMenu(int id, Inventory inventory, BlockPos pos) {
        super(ModMenuTypes.RESEARCH_TABLE.get(), id);
        access = ContainerLevelAccess.create(inventory.player.level(), pos);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.RESEARCH_TABLE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
