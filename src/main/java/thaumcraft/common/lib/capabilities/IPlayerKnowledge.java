package thaumcraft.common.lib.capabilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

import java.util.Map;
import java.util.Set;

public interface IPlayerKnowledge extends INBTSerializable<CompoundTag> {
    int getWarpPermanent();

    void setWarpPermanent(int amount);

    void addWarpPermanent(int amount);

    int getWarpSticky();

    void setWarpSticky(int amount);

    void addWarpSticky(int amount);

    int getWarpTemporary();

    void setWarpTemporary(int amount);

    void addWarpTemporary(int amount);

    int getTotalWarp();

    int getWarpCounter();

    void setWarpCounter(int amount);

    boolean hasDiscoveredAspect(String aspectId);

    void discoverAspect(String aspectId);

    Map<String, Integer> getAspectPools();

    int getAspectPool(String aspectId);

    boolean setAspectPool(String aspectId, int amount);

    boolean addAspectPool(String aspectId, int amount);

    boolean hasInitializedAspects();

    void setInitializedAspects(boolean initialized);

    Set<String> getScannedEntities();

    void scanEntity(String entityId);

    Set<String> getScannedItems();

    void scanItem(String itemId);

    Set<String> getScannedPhenomena();

    void scanPhenomenon(String key);

    Set<String> getCompletedResearch();

    boolean isResearchComplete(String key);

    void completeResearch(String key);

    void removeResearch(String key);

    int getRunicCharge();

    void setRunicCharge(int amount);

    int getRunicChargeMax();

    void setRunicChargeMax(int amount);

    void reset();

    void copyFrom(IPlayerKnowledge source);
}
