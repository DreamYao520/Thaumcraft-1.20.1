package thaumcraft.common.tiles;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import thaumcraft.api.aspects.*;
import thaumcraft.common.blocks.BlockAlchemyFurnace;
import thaumcraft.common.lib.research.ItemAspectRegistry;
import thaumcraft.common.registry.*;

public final class TileAlchemyFurnace extends BlockEntity implements Container {
    public static final int CAPACITY = 50;
    private final NonNullList<ItemStack> items =
            NonNullList.withSize(2, ItemStack.EMPTY);
    private AspectList aspects = new AspectList();
    private int burnTime;
    private int currentBurnTime;
    private int cookTime;
    private int smeltTime = 100;
    private boolean speedBoost;
    private int ticks;

    public TileAlchemyFurnace(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALCHEMY_FURNACE.get(), pos, state);
    }

    public int getStoredEssentia() { return aspects.visSize(); }
    public int getBurnTime() { return burnTime; }
    public int getCookTime() { return cookTime; }

    public boolean insertOne(ItemStack held) {
        int slot = ForgeHooks.getBurnTime(held, RecipeType.SMELTING) > 0 ? 1 : 0;
        if (slot == 0 && ItemAspectRegistry.get(held).size() == 0) return false;
        ItemStack stored = items.get(slot);
        if (!stored.isEmpty() && !ItemStack.isSameItemSameTags(stored, held)
                || !stored.isEmpty() && stored.getCount() >= stored.getMaxStackSize()) {
            return false;
        }
        if (stored.isEmpty()) items.set(slot, held.copyWithCount(1));
        else stored.grow(1);
        held.shrink(1);
        sync();
        return true;
    }

    public ItemStack removeLast() {
        for (int slot = 0; slot < items.size(); slot++) {
            if (!items.get(slot).isEmpty()) return removeItem(slot, 64);
        }
        return ItemStack.EMPTY;
    }

    public static void serverTick(Level level, BlockPos pos,
            BlockState state, TileAlchemyFurnace furnace) {
        furnace.ticks++;
        boolean wasBurning = furnace.burnTime > 0;
        if (furnace.burnTime > 0) furnace.burnTime--;
        furnace.pushToAlembics();
        if (furnace.burnTime == 0 && furnace.canSmelt()) {
            ItemStack fuel = furnace.items.get(1);
            int fuelTime = ForgeHooks.getBurnTime(fuel, RecipeType.SMELTING);
            if (fuelTime > 0) {
                furnace.burnTime = furnace.currentBurnTime = fuelTime;
                furnace.speedBoost = fuel.is(ModItems.ALUMENTUM.get());
                Item item = fuel.getItem();
                fuel.shrink(1);
                if (fuel.isEmpty()) {
                    furnace.items.set(1, item.hasCraftingRemainingItem()
                            ? new ItemStack(item.getCraftingRemainingItem())
                            : ItemStack.EMPTY);
                }
            }
        }
        if (furnace.burnTime > 0 && furnace.canSmelt()) {
            if (++furnace.cookTime >= furnace.smeltTime) {
                furnace.cookTime = 0;
                furnace.smelt();
            }
        } else furnace.cookTime = 0;
        boolean burning = furnace.burnTime > 0;
        if (wasBurning != burning) {
            level.setBlock(pos, state.setValue(BlockAlchemyFurnace.LIT, burning), 3);
        }
        if (furnace.ticks % 20 == 0) furnace.setChanged();
    }

    private boolean canSmelt() {
        ItemStack input = items.get(0);
        if (input.isEmpty()) return false;
        AspectList tags = ItemAspectRegistry.get(input);
        int amount = tags.visSize();
        if (amount <= 0 || amount > CAPACITY - aspects.visSize()) return false;
        smeltTime = Math.max(20, amount * 10);
        return true;
    }

    private void smelt() {
        AspectList tags = ItemAspectRegistry.get(items.get(0));
        aspects.add(tags);
        items.get(0).shrink(1);
        if (items.get(0).isEmpty()) items.set(0, ItemStack.EMPTY);
        sync();
    }

    private void pushToAlembics() {
        int interval = speedBoost ? 20 : 40;
        if (level == null || aspects.size() == 0 || ticks % interval != 0) return;
        for (int y = 1; y <= 4; y++) {
            if (!(level.getBlockEntity(worldPosition.above(y))
                    instanceof TileAlembic alembic)) break;
            Aspect preferred = alembic.essentiaType();
            if (preferred != null && aspects.getAmount(preferred) > 0
                    && alembic.insertEssentia(preferred, 1)) {
                aspects.remove(preferred, 1);
                sync();
                return;
            }
        }
        for (int y = 1; y <= 4; y++) {
            if (!(level.getBlockEntity(worldPosition.above(y))
                    instanceof TileAlembic alembic)) break;
            if (alembic.essentiaAmount() != 0) continue;
            Aspect[] available = aspects.getAspectsSortedAmount();
            if (available.length > 0 && alembic.insertEssentia(available[0], 1)) {
                aspects.remove(available[0], 1);
                sync();
                return;
            }
        }
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(
                worldPosition, getBlockState(), getBlockState(), 3);
    }
    @Override public int getContainerSize() { return 2; }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
        if (!removed.isEmpty()) sync();
        return removed;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        sync();
    }
    @Override public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
    }
    @Override public void clearContent() { items.clear(); sync(); }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putShort("BurnTime", (short) burnTime);
        tag.putShort("CurrentBurnTime", (short) currentBurnTime);
        tag.putShort("CookTime", (short) cookTime);
        tag.putShort("Vis", (short) aspects.visSize());
        tag.putBoolean("speedBoost", speedBoost);
        aspects.writeToNBT(tag);
        ContainerHelper.saveAllItems(tag, items);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        burnTime = tag.getShort("BurnTime");
        currentBurnTime = tag.getShort("CurrentBurnTime");
        cookTime = tag.getShort("CookTime");
        speedBoost = tag.getBoolean("speedBoost");
        aspects = new AspectList();
        aspects.readFromNBT(tag);
        ContainerHelper.loadAllItems(tag, items);
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override public void onDataPacket(Connection connection,
            ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) load(packet.getTag());
    }
}
