package thaumcraft.common.lib.capabilities;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PlayerKnowledgeProvider implements ICapabilitySerializable<CompoundTag> {
    private final IPlayerKnowledge knowledge = new PlayerKnowledge();
    private final LazyOptional<IPlayerKnowledge> optional = LazyOptional.of(() -> knowledge);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> capability, @Nullable Direction side) {
        return capability == PlayerKnowledgeCapability.INSTANCE
                ? optional.cast()
                : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return knowledge.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        knowledge.deserializeNBT(tag);
    }

    public void invalidate() {
        optional.invalidate();
    }
}
