package thaumcraft.common.lib.capabilities;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LazyOptional;

public final class PlayerKnowledgeApi {
    private PlayerKnowledgeApi() {
    }

    public static LazyOptional<IPlayerKnowledge> get(Player player) {
        return player == null
                ? LazyOptional.empty()
                : player.getCapability(PlayerKnowledgeCapability.INSTANCE);
    }
}
