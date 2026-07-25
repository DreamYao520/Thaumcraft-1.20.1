package thaumcraft.common.lib.research;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.lib.capabilities.PlayerKnowledge;
import thaumcraft.common.lib.research.EntityScanService.EntityScanOutcome;

class EntityScanServiceTest {
    @Test
    void recordsEntityIdentitySeparatelyAndRewardsAspects() {
        PlayerKnowledge knowledge = new PlayerKnowledge();
        knowledge.discoverAspect(Aspect.MOTION.getTag());
        knowledge.discoverAspect(Aspect.LIFE.getTag());
        AspectList aspects = new AspectList().add(Aspect.BEAST, 3);

        assertEquals(EntityScanOutcome.SUCCESS,
                EntityScanService.scan(
                        knowledge, "@minecraft:cow", aspects).outcome());
        assertTrue(knowledge.getScannedEntities().contains("@minecraft:cow"));
        assertTrue(knowledge.getScannedItems().isEmpty());
        assertEquals(5, knowledge.getAspectPool(Aspect.BEAST.getTag()));
        assertEquals(EntityScanOutcome.ALREADY_SCANNED,
                EntityScanService.scan(
                        knowledge, "@minecraft:cow", aspects).outcome());
    }

    @Test
    void appliesParentKnowledgeGateToEntities() {
        PlayerKnowledge knowledge = new PlayerKnowledge();

        assertEquals(EntityScanOutcome.MISSING_PARENT_ASPECTS,
                EntityScanService.scan(
                        knowledge,
                        "@minecraft:cow",
                        new AspectList().add(Aspect.BEAST, 3)).outcome());
    }
}
