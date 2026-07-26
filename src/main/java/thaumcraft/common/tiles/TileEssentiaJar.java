package thaumcraft.common.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.items.ItemEssence;
import thaumcraft.common.registry.ModBlockEntities;
import thaumcraft.common.lib.essentia.EssentiaStorage;

public final class TileEssentiaJar extends BlockEntity implements EssentiaStorage {
    public static final int CAPACITY = 64;
    private Aspect aspect;
    private Aspect filter;
    private int amount;

    public TileEssentiaJar(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESSENTIA_JAR.get(), pos, state);
    }

    public Aspect getAspect() { return aspect; }
    public int getAmount() { return amount; }
    public Aspect getFilter() { return filter; }
    public void setFilter(Aspect filter) { this.filter = filter; sync(); }
    @Override public Aspect essentiaType() { return aspect; }
    @Override public int essentiaAmount() { return amount; }
    @Override public int essentiaCapacity() { return CAPACITY; }

    public boolean insert(Aspect incoming, int quantity) {
        if (incoming == null || quantity <= 0 || amount + quantity > CAPACITY
                || filter != null && filter != incoming
                || aspect != null && aspect != incoming) return false;
        aspect = incoming;
        amount += quantity;
        sync();
        return true;
    }
    @Override public boolean insertEssentia(Aspect incoming, int quantity) {
        return insert(incoming, quantity);
    }

    public boolean drain(Aspect requested, int quantity) {
        if (requested == null || requested != aspect || quantity <= 0
                || amount < quantity) return false;
        amount -= quantity;
        if (amount == 0) aspect = null;
        sync();
        return true;
    }
    @Override public boolean extractEssentia(Aspect requested, int quantity) {
        return drain(requested, quantity);
    }

    public ItemStack extractPhial() {
        if (aspect == null || amount < ItemEssence.PHIAL_AMOUNT) return ItemStack.EMPTY;
        Aspect extracted = aspect;
        drain(extracted, ItemEssence.PHIAL_AMOUNT);
        return ItemEssence.create(extracted, ItemEssence.PHIAL_AMOUNT);
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(
                worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (aspect != null) tag.putString("Aspect", aspect.getTag());
        if (filter != null) tag.putString("AspectFilter", filter.getTag());
        tag.putInt("Amount", amount);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        aspect = Aspect.getAspect(tag.getString("Aspect"));
        filter = Aspect.getAspect(tag.getString("AspectFilter"));
        amount = aspect == null ? 0 : Math.max(0, Math.min(CAPACITY, tag.getInt("Amount")));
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
