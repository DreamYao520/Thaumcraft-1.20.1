package thaumcraft.common.lib.capabilities;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerKnowledgeTest {
    @Test
    void roundTripsPersistentPlayerState() {
        PlayerKnowledge original = new PlayerKnowledge();
        original.setWarpPermanent(8);
        original.setWarpSticky(5);
        original.setWarpTemporary(3);
        original.setWarpCounter(11);
        original.setRunicCharge(7);
        original.setRunicChargeMax(12);
        original.setInitializedAspects(true);
        original.discoverAspect("aer");
        original.setAspectPool("aer", 14);
        original.scanEntity("minecraft:zombie");
        original.scanItem("minecraft:diamond");
        original.scanPhenomenon("thaumcraft:node");
        original.completeResearch("FIRSTSTEPS");

        CompoundTag serialized = original.serializeNBT();
        PlayerKnowledge restored = new PlayerKnowledge();
        restored.deserializeNBT(serialized);

        assertEquals(16, restored.getTotalWarp());
        assertEquals(11, restored.getWarpCounter());
        assertEquals(7, restored.getRunicCharge());
        assertEquals(12, restored.getRunicChargeMax());
        assertTrue(restored.hasInitializedAspects());
        assertTrue(restored.hasDiscoveredAspect("aer"));
        assertEquals(14, restored.getAspectPool("aer"));
        assertTrue(restored.getScannedEntities().contains("minecraft:zombie"));
        assertTrue(restored.getScannedItems().contains("minecraft:diamond"));
        assertTrue(restored.getScannedPhenomena().contains("thaumcraft:node"));
        assertTrue(restored.isResearchComplete("FIRSTSTEPS"));
    }

    @Test
    void clampsMutableCountersAndRemovesSupersededScanKeys() {
        PlayerKnowledge knowledge = new PlayerKnowledge();
        knowledge.setWarpPermanent(-2);
        knowledge.addWarpPermanent(4);
        knowledge.addWarpPermanent(-20);
        knowledge.setRunicCharge(-1);
        knowledge.setRunicChargeMax(-2);
        knowledge.setAspectPool("terra", -5);
        knowledge.scanItem("@oreIron");
        knowledge.scanItem("#oreIron");

        assertEquals(0, knowledge.getWarpPermanent());
        assertEquals(0, knowledge.getRunicCharge());
        assertEquals(0, knowledge.getRunicChargeMax());
        assertEquals(0, knowledge.getAspectPool("terra"));
        assertFalse(knowledge.getScannedItems().contains("@oreIron"));
        assertTrue(knowledge.getScannedItems().contains("#oreIron"));
    }

    @Test
    void resetClearsAllPersistentState() {
        PlayerKnowledge knowledge = new PlayerKnowledge();
        knowledge.setWarpSticky(5);
        knowledge.discoverAspect("ignis");
        knowledge.scanEntity("minecraft:cow");
        knowledge.completeResearch("ALCHEMY");

        knowledge.reset();

        assertEquals(0, knowledge.getTotalWarp());
        assertTrue(knowledge.getAspectPools().isEmpty());
        assertTrue(knowledge.getScannedEntities().isEmpty());
        assertTrue(knowledge.getCompletedResearch().isEmpty());
    }
}
