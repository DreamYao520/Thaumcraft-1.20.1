package thaumcraft.common.network.packet;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import thaumcraft.common.container.ResearchTableMenu;
import thaumcraft.common.lib.research.AspectCombinationService;

public record AspectCombinationPacket(String first, String second) {
    public static void encode(
            AspectCombinationPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.first, 32);
        buffer.writeUtf(packet.second, 32);
    }

    public static AspectCombinationPacket decode(FriendlyByteBuf buffer) {
        return new AspectCombinationPacket(
                buffer.readUtf(32), buffer.readUtf(32));
    }

    public static void handle(AspectCombinationPacket packet,
            Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null
                    && sender.containerMenu instanceof ResearchTableMenu menu
                    && menu.stillValid(sender)) {
                AspectCombinationService.combine(
                        sender, packet.first, packet.second);
            }
        });
        context.setPacketHandled(true);
    }
}
