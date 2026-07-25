package thaumcraft.common.network;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import thaumcraft.common.network.packet.PlayerKnowledgeSyncPacket;
import thaumcraft.common.network.packet.AspectCombinationPacket;

public final class ThaumcraftNetwork {
    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(Thaumcraft.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);
    private static int nextPacketId;
    private static boolean registered;

    private ThaumcraftNetwork() {
    }

    public static synchronized void registerPackets() {
        if (registered) {
            return;
        }
        CHANNEL.registerMessage(
                nextPacketId++,
                PlayerKnowledgeSyncPacket.class,
                PlayerKnowledgeSyncPacket::encode,
                PlayerKnowledgeSyncPacket::decode,
                PlayerKnowledgeSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(
                nextPacketId++,
                AspectCombinationPacket.class,
                AspectCombinationPacket::encode,
                AspectCombinationPacket::decode,
                AspectCombinationPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        registered = true;
    }

    public static void syncPlayerKnowledge(ServerPlayer player) {
        PlayerKnowledgeApi.get(player).ifPresent(knowledge ->
                CHANNEL.send(
                        PacketDistributor.PLAYER.with(() -> player),
                        new PlayerKnowledgeSyncPacket(knowledge.serializeNBT())));
    }

    public static void combineAspects(String first, String second) {
        CHANNEL.sendToServer(new AspectCombinationPacket(first, second));
    }
}
