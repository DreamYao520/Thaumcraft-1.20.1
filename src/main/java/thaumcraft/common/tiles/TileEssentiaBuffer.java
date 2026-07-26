package thaumcraft.common.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.lib.essentia.*;
import thaumcraft.common.registry.ModBlockEntities;

public final class TileEssentiaBuffer extends BlockEntity implements EssentiaStorage {
    public static final int CAPACITY = 8;
    private Aspect aspect;
    private int amount;
    private int ticks;
    public TileEssentiaBuffer(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESSENTIA_BUFFER.get(), pos, state);
    }
    @Override public Aspect essentiaType() { return aspect; }
    @Override public int essentiaAmount() { return amount; }
    @Override public int essentiaCapacity() { return CAPACITY; }
    @Override public boolean insertEssentia(Aspect incoming, int quantity) {
        if (incoming == null || quantity <= 0 || amount + quantity > CAPACITY
                || aspect != null && aspect != incoming) return false;
        aspect = incoming; amount += quantity; sync(); return true;
    }
    @Override public boolean extractEssentia(Aspect requested, int quantity) {
        if (requested != aspect || quantity <= 0 || amount < quantity) return false;
        amount -= quantity;
        if (amount == 0) aspect = null;
        sync(); return true;
    }
    public static void serverTick(Level level, BlockPos pos,
            BlockState state, TileEssentiaBuffer buffer) {
        if (++buffer.ticks % 10 == 0 && buffer.aspect != null
                && EssentiaNetwork.route(level, pos, buffer.aspect)) {
            buffer.extractEssentia(buffer.aspect, 1);
        }
    }
    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(
                worldPosition, getBlockState(), getBlockState(), 3);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (aspect != null) tag.putString("Aspect", aspect.getTag());
        tag.putInt("Amount", amount);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        aspect = Aspect.getAspect(tag.getString("Aspect"));
        amount = aspect == null ? 0 : Math.max(0, Math.min(CAPACITY, tag.getInt("Amount")));
    }
}
