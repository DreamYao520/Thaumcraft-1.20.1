package thaumcraft.common.container;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import thaumcraft.api.crafting.ArcaneRecipeDefinition;
import thaumcraft.common.items.wands.ItemWandCasting;
import thaumcraft.common.lib.crafting.ArcaneRecipeRegistry;
import thaumcraft.common.registry.ModBlocks;
import thaumcraft.common.registry.ModMenuTypes;
import thaumcraft.common.tiles.TileArcaneWorkbench;
import thaumcraft.common.lib.research.ResearchService;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import net.minecraft.server.level.ServerPlayer;

public final class ArcaneWorkbenchMenu extends AbstractContainerMenu {
    private final Container inventory;
    private final ResultContainer result = new ResultContainer();
    private final ContainerLevelAccess access;
    private ArcaneRecipeDefinition matched;

    public ArcaneWorkbenchMenu(int id, Inventory playerInventory, BlockPos pos) {
        this(id, playerInventory,
                playerInventory.player.level().getBlockEntity(pos)
                        instanceof TileArcaneWorkbench tile
                        ? tile : new SimpleContainer(10));
    }

    public ArcaneWorkbenchMenu(
            int id, Inventory playerInventory, Container inventory) {
        super(ModMenuTypes.ARCANE_WORKBENCH.get(), id);
        checkContainerSize(inventory, 10);
        this.inventory = inventory;
        this.access = inventory instanceof TileArcaneWorkbench tile
                ? ContainerLevelAccess.create(tile.getLevel(), tile.getBlockPos())
                : ContainerLevelAccess.NULL;
        addSlot(new ResultSlot(playerInventory.player, 160, 64));
        addSlot(new Slot(inventory, 9, 160, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return ItemWandCasting.isWand(stack);
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new Slot(
                        inventory, column + row * 3,
                        40 + column * 24, 40 + row * 24));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        playerInventory, column + row * 9 + 9,
                        16 + column * 18, 151 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(
                    playerInventory, column,
                    16 + column * 18, 209));
        }
        inventory.startOpen(playerInventory.player);
        updateResult();
    }

    @Override
    public void slotsChanged(Container container) {
        updateResult();
        super.slotsChanged(container);
    }

    private void updateResult() {
        List<ItemStack> inputs = new ArrayList<>(9);
        for (int index = 0; index < 9; index++) {
            inputs.add(inventory.getItem(index));
        }
        matched = ArcaneRecipeRegistry.find(inputs).orElse(null);
        ItemStack wand = inventory.getItem(9);
        boolean craftable = matched != null
                && ItemWandCasting.isWand(wand)
                && ItemWandCasting.consumeAllVis(
                        wand, matched.visCost(), false);
        result.setItem(0, craftable ? matched.result().copy() : ItemStack.EMPTY);
        broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.ARCANE_WORKBENCH.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack moved = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return moved;
        }
        ItemStack source = slot.getItem();
        moved = source.copy();
        if (index == 0) {
            if (!moveItemStackTo(source, 11, 47, true)) return ItemStack.EMPTY;
        } else if (index >= 11) {
            if (ItemWandCasting.isWand(source)) {
                if (!moveItemStackTo(source, 1, 2, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(source, 2, 11, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 11, 47, false)) {
            return ItemStack.EMPTY;
        }
        if (source.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, source);
        return moved;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        inventory.stopOpen(player);
    }

    private final class ResultSlot extends Slot {
        private final Player player;

        private ResultSlot(Player player, int x, int y) {
            super(result, 0, x, y);
            this.player = player;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            ItemStack wand = inventory.getItem(9);
            if (matched == null
                    || !ItemWandCasting.consumeAllVis(
                            wand, matched.visCost(), true)) {
                return;
            }
            for (int index = 0; index < 9; index++) {
                if (!inventory.getItem(index).isEmpty()) {
                    inventory.removeItem(index, 1);
                }
            }
            inventory.setChanged();
            if (player instanceof ServerPlayer serverPlayer) {
                ResearchService.complete(serverPlayer, "ARCANE_WORKBENCH");
                PlayerKnowledgeApi.sync(serverPlayer);
            }
            updateResult();
            super.onTake(player, stack);
        }

        @Override
        public boolean mayPickup(Player player) {
            return matched != null && !getItem().isEmpty();
        }
    }
}
