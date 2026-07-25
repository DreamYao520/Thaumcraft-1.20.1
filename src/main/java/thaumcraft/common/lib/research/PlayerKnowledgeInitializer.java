package thaumcraft.common.lib.research;

import net.minecraft.util.RandomSource;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.lib.capabilities.IPlayerKnowledge;

public final class PlayerKnowledgeInitializer {
    private PlayerKnowledgeInitializer() {
    }

    public static boolean initializePrimalAspects(
            IPlayerKnowledge knowledge,
            RandomSource random) {
        if (knowledge == null || random == null || knowledge.hasInitializedAspects()) {
            return false;
        }
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            knowledge.setAspectPool(aspect.getTag(), 15 + random.nextInt(5));
        }
        knowledge.setInitializedAspects(true);
        return true;
    }
}
