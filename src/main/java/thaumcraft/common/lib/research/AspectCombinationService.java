package thaumcraft.common.lib.research;

import net.minecraft.server.level.ServerPlayer;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.lib.capabilities.*;

public final class AspectCombinationService {
    private AspectCombinationService() {
    }

    public static boolean combine(
            ServerPlayer player, String firstTag, String secondTag) {
        Aspect first = Aspect.getAspect(firstTag);
        Aspect second = Aspect.getAspect(secondTag);
        if (player == null || first == null || second == null || first == second) {
            return false;
        }
        Aspect result = findResult(first, second);
        if (result == null) return false;
        boolean[] changed = {false};
        PlayerKnowledgeApi.get(player).ifPresent(knowledge -> {
            if (!knowledge.isResearchComplete("RESEARCH_TABLE")
                    || knowledge.getAspectPool(first.getTag()) < 1
                    || knowledge.getAspectPool(second.getTag()) < 1) return;
            knowledge.addAspectPool(first.getTag(), -1);
            knowledge.addAspectPool(second.getTag(), -1);
            knowledge.discoverAspect(result.getTag());
            knowledge.addAspectPool(result.getTag(), 1);
            changed[0] = true;
        });
        if (changed[0]) {
            ResearchService.complete(player, "ASPECT_COMBINATION");
            PlayerKnowledgeApi.sync(player);
        }
        return changed[0];
    }

    static Aspect findResult(Aspect first, Aspect second) {
        if (first == null || second == null || first == second) return null;
        return Aspect.getCompoundAspects().stream()
                .filter(aspect -> componentsMatch(aspect, first, second))
                .findFirst().orElse(null);
    }

    static boolean componentsMatch(
            Aspect compound, Aspect first, Aspect second) {
        Aspect[] components = compound.getComponents();
        return components.length == 2
                && (components[0] == first && components[1] == second
                || components[0] == second && components[1] == first);
    }
}
