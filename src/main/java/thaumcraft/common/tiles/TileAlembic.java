package thaumcraft.common.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.items.ItemEssence;
import thaumcraft.common.lib.essentia.*;
import thaumcraft.common.registry.ModBlockEntities;

public final class TileAlembic extends BlockEntity implements EssentiaStorage {
    public static final int CAPACITY = 32;
    private Aspect aspect;
    private int amount;
    private int ticks;

    public TileAlembic(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALEMBIC.get(), pos, state);
    }
    @Override public Aspect essentiaType() { return aspect; }
    @Override public int essentiaAmount() { return amount; }
    @Override public int essentiaCapacity() { return CAPACITY; }
    @Override public boolean insertEssentia(Aspect incoming, int quantity) {
        if (incoming == null || quantity <= 0 || amount + quantity > CAPACITY
                || aspect != null && aspect != incoming) return false;
        aspect = incoming;
        amount += quantity;
        sync();
        return true;
    }
    @Override public boolean extractEssentia(Aspect requested, int quantity) {
        if (requested != aspect || quantity <= 0 || amount < quantity) return false;
        amount -= quantity;
        if (amount == 0) aspect = null;
        sync();
        return true;
    }
    public ItemStack extractPhial() {
        if (aspect == null || amount < ItemEssence.PHIAL_AMOUNT) return ItemStack.EMPTY;
        Aspect bottled = aspect;
        extractEssentia(bottled, ItemEssence.PHIAL_AMOUNT);
        return ItemEssence.create(bottled, ItemEssence.PHIAL_AMOUNT);
    }
    public static void serverTick(Level level, BlockPos pos,
            BlockState state, TileAlembic alembic) {
        if (++alembic.ticks % 10 == 0 && alembic.aspect != null
                && EssentiaNetwork.route(level, pos, alembic.aspect)) {
            alembic.extractEssentia(alembic.aspect, 1);
        }
    }
    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(
                worldPosition, getBlockState(), getBlockState(), 3);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (aspect != null) tag.putString("aspect", aspect.getTag());
        tag.putInt("amount", amount);
        tag.putInt("maxAmount", CAPACITY);
        tag.putByte("facing", (byte) 2);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        aspect = Aspect.getAspect(tag.getString("aspect"));
        amount = aspect == null ? 0 : Math.max(0, Math.min(CAPACITY, tag.getInt("amount")));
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
