package thaumcraft.common.lib.capabilities;

import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.LazyOptional;
import thaumcraft.common.network.ThaumcraftNetwork;

public final class PlayerKnowledgeApi {
    private PlayerKnowledgeApi() {
    }

    public static LazyOptional<IPlayerKnowledge> get(Player player) {
        return player == null
                ? LazyOptional.empty()
                : player.getCapability(PlayerKnowledgeCapability.INSTANCE);
    }

    /**
     * Sends the complete knowledge state to the owning client. Server-side
     * gameplay code must call this after mutating knowledge.
     */
    public static void sync(ServerPlayer player) {
        if (player != null) {
            ThaumcraftNetwork.syncPlayerKnowledge(player);
        }
    }
}
