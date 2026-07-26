package thaumcraft.common.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.common.registry.ModBlockEntities;
import thaumcraft.common.registry.ModBlocks;

public final class TilePortableHole extends BlockEntity {
    private BlockState original = Blocks.STONE.defaultBlockState();
    private int remaining;

    public TilePortableHole(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PORTABLE_HOLE.get(), pos, state);
    }

    public void initialize(BlockState original, int duration) {
        this.original = original;
        this.remaining = duration;
        setChanged();
    }

    public static void serverTick(
            Level level, BlockPos pos,
            BlockState state, TilePortableHole hole) {
        if (hole.remaining > 0 && --hole.remaining == 0) {
            hole.restoreNow();
        }
    }

    public void restoreNow() {
        if (level instanceof ServerLevel
                && level.getBlockState(worldPosition).is(
                        ModBlocks.PORTABLE_HOLE.get())) {
            level.setBlock(worldPosition, original, 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("original", NbtUtils.writeBlockState(original));
        tag.putInt("countdown", remaining);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("original")) {
            original = NbtUtils.readBlockState(
                    net.minecraft.core.registries.BuiltInRegistries.BLOCK
                            .asLookup(),
                    tag.getCompound("original"));
        }
        remaining = tag.getInt("countdown");
    }
}
