package thaumcraft.common.lib.research;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.lib.capabilities.PlayerKnowledge;
import thaumcraft.common.lib.research.ItemScanService.ItemScanOutcome;

class ItemScanServiceTest {
    @Test
    void initializesAllPrimalAspectPoolsOnce() {
        PlayerKnowledge knowledge = new PlayerKnowledge();

        assertTrue(PlayerKnowledgeInitializer.initializePrimalAspects(
                knowledge, RandomSource.create(42)));
        assertEquals(6, knowledge.getAspectPools().size());
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            int amount = knowledge.getAspectPool(aspect.getTag());
            assertTrue(amount >= 15 && amount <= 19);
        }
        assertTrue(knowledge.hasInitializedAspects());
    }

    @Test
    void requiresCompoundParentsThenAwardsDiscoveryBonus() {
        PlayerKnowledge knowledge = new PlayerKnowledge();
        AspectList aspects = new AspectList().add(Aspect.LIFE, 3);

        assertEquals(ItemScanOutcome.MISSING_PARENT_ASPECTS,
                ItemScanService.scan(knowledge, "@minecraft:apple", aspects).outcome());

        knowledge.discoverAspect(Aspect.WATER.getTag());
        knowledge.discoverAspect(Aspect.EARTH.getTag());
        assertEquals(ItemScanOutcome.SUCCESS,
                ItemScanService.scan(knowledge, "@minecraft:apple", aspects).outcome());
        assertEquals(5, knowledge.getAspectPool(Aspect.LIFE.getTag()));
        assertTrue(knowledge.getScannedItems().contains("@minecraft:apple"));
        assertEquals(ItemScanOutcome.ALREADY_SCANNED,
                ItemScanService.scan(knowledge, "@minecraft:apple", aspects).outcome());
    }

    @Test
    void appliesLegacyHighPoolDiminishingReturns() {
        PlayerKnowledge knowledge = new PlayerKnowledge();
        knowledge.discoverAspect(Aspect.EARTH.getTag());
        knowledge.setAspectPool(Aspect.EARTH.getTag(), 126);

        ItemScanService.scan(
                knowledge,
                "@minecraft:stone",
                new AspectList().add(Aspect.EARTH, 9));

        assertEquals(127, knowledge.getAspectPool(Aspect.EARTH.getTag()));
    }
}
