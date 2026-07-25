package thaumcraft.client.network;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;

public final class ClientPlayerKnowledgeSync {
    private ClientPlayerKnowledgeSync() {
    }

    public static void apply(CompoundTag data) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            PlayerKnowledgeApi.get(minecraft.player).ifPresent(
                    knowledge -> knowledge.deserializeNBT(data));
        }
    }
}
