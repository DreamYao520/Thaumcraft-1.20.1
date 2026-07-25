package thaumcraft.common.lib.capabilities;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public final class PlayerKnowledgeCapability {
    public static final Capability<IPlayerKnowledge> INSTANCE =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private PlayerKnowledgeCapability() {
    }
}
