package thaumcraft.common.lib.research;

import net.minecraft.server.level.ServerPlayer;
import thaumcraft.api.research.ResearchDefinition;
import thaumcraft.common.lib.capabilities.IPlayerKnowledge;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;

public final class ResearchService {
    private ResearchService() {
    }

    public static CompletionResult complete(ServerPlayer player, String key) {
        if (player == null) {
            return CompletionResult.NO_KNOWLEDGE;
        }
        CompletionResult[] result = {CompletionResult.NO_KNOWLEDGE};
        PlayerKnowledgeApi.get(player).ifPresent(
                knowledge -> result[0] = complete(knowledge, key));
        return result[0];
    }

    static CompletionResult complete(IPlayerKnowledge knowledge, String key) {
        ResearchDefinition definition = ResearchRegistry.get(key);
        if (definition == null) {
            return CompletionResult.UNKNOWN_RESEARCH;
        }
        if (knowledge.isResearchComplete(key)) {
            return CompletionResult.ALREADY_COMPLETE;
        }
        for (String parent : definition.parents()) {
            if (!knowledge.isResearchComplete(parent)) {
                return CompletionResult.MISSING_PARENT;
            }
        }
        knowledge.completeResearch(key);
        return CompletionResult.COMPLETED;
    }

    public enum CompletionResult {
        COMPLETED,
        ALREADY_COMPLETE,
        MISSING_PARENT,
        UNKNOWN_RESEARCH,
        NO_KNOWLEDGE
    }
}
