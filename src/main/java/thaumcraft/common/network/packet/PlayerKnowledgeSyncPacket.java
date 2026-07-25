package thaumcraft.common.network.packet;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import thaumcraft.client.network.ClientPlayerKnowledgeSync;

public record PlayerKnowledgeSyncPacket(CompoundTag data) {
    public PlayerKnowledgeSyncPacket {
        data = Objects.requireNonNull(data, "data").copy();
    }

    public static void encode(PlayerKnowledgeSyncPacket packet, FriendlyByteBuf buffer) {
        buffer.writeNbt(packet.data);
    }

    public static PlayerKnowledgeSyncPacket decode(FriendlyByteBuf buffer) {
        CompoundTag data = buffer.readNbt();
        if (data == null) {
            throw new IllegalArgumentException("Missing player knowledge payload");
        }
        return new PlayerKnowledgeSyncPacket(data);
    }

    public static void handle(
            PlayerKnowledgeSyncPacket packet,
            Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> ClientPlayerKnowledgeSync.apply(packet.data)));
        context.setPacketHandled(true);
    }
}
