package thaumcraft.common.lib.capabilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class PlayerKnowledge implements IPlayerKnowledge {
    private static final String TAG_WARP_PERM = "warpPerm";
    private static final String TAG_WARP_STICKY = "warpSticky";
    private static final String TAG_WARP_TEMP = "warpTemp";
    private static final String TAG_WARP_COUNTER = "warpCounter";
    private static final String TAG_DISCOVERED_ASPECTS = "discoveredAspects";
    private static final String TAG_INITIALIZED_ASPECTS = "initializedAspects";
    private static final String TAG_SCANNED_ENTITIES = "scannedEntities";
    private static final String TAG_SCANNED_ITEMS = "scannedItems";
    private static final String TAG_SCANNED_PHENOMENA = "scannedPhenomena";
    private static final String TAG_RESEARCH_COMPLETE = "researchComplete";
    private static final String TAG_RUNIC_CHARGE = "runicCharge";
    private static final String TAG_RUNIC_CHARGE_MAX = "runicChargeMax";

    private int warpPermanent;
    private int warpSticky;
    private int warpTemporary;
    private int warpCounter;
    private int runicCharge;
    private int runicChargeMax;
    private boolean initializedAspects;

    // Presence means discovered; the value is the current research pool.
    private final Map<String, Integer> aspectPools = new HashMap<>();
    private final Set<String> scannedEntities = new HashSet<>();
    private final Set<String> scannedItems = new HashSet<>();
    private final Set<String> scannedPhenomena = new HashSet<>();
    private final Set<String> completedResearch = new HashSet<>();

    @Override
    public int getWarpPermanent() {
        return warpPermanent;
    }

    @Override
    public void setWarpPermanent(int amount) {
        warpPermanent = nonNegative(amount);
    }

    @Override
    public void addWarpPermanent(int amount) {
        warpPermanent = addClamped(warpPermanent, amount);
    }

    @Override
    public int getWarpSticky() {
        return warpSticky;
    }

    @Override
    public void setWarpSticky(int amount) {
        warpSticky = nonNegative(amount);
    }

    @Override
    public void addWarpSticky(int amount) {
        warpSticky = addClamped(warpSticky, amount);
    }

    @Override
    public int getWarpTemporary() {
        return warpTemporary;
    }

    @Override
    public void setWarpTemporary(int amount) {
        warpTemporary = nonNegative(amount);
    }

    @Override
    public void addWarpTemporary(int amount) {
        warpTemporary = addClamped(warpTemporary, amount);
    }

    @Override
    public int getTotalWarp() {
        return addClamped(addClamped(warpPermanent, warpSticky), warpTemporary);
    }

    @Override
    public int getWarpCounter() {
        return warpCounter;
    }

    @Override
    public void setWarpCounter(int amount) {
        warpCounter = nonNegative(amount);
    }

    @Override
    public boolean hasDiscoveredAspect(String aspectId) {
        return aspectId != null && aspectPools.containsKey(aspectId);
    }

    @Override
    public void discoverAspect(String aspectId) {
        if (isValidKey(aspectId)) {
            aspectPools.putIfAbsent(aspectId, 0);
        }
    }

    @Override
    public Map<String, Integer> getAspectPools() {
        return Collections.unmodifiableMap(aspectPools);
    }

    @Override
    public int getAspectPool(String aspectId) {
        return aspectPools.getOrDefault(aspectId, 0);
    }

    @Override
    public boolean setAspectPool(String aspectId, int amount) {
        if (!isValidKey(aspectId)) {
            return false;
        }
        int updated = nonNegative(amount);
        Integer previous = aspectPools.put(aspectId, updated);
        return previous == null || previous != updated;
    }

    @Override
    public boolean addAspectPool(String aspectId, int amount) {
        if (!isValidKey(aspectId) || amount == 0) {
            return false;
        }
        int current = aspectPools.getOrDefault(aspectId, 0);
        int updated = addClamped(current, amount);
        aspectPools.put(aspectId, updated);
        return current != updated;
    }

    @Override
    public boolean hasInitializedAspects() {
        return initializedAspects;
    }

    @Override
    public void setInitializedAspects(boolean initialized) {
        initializedAspects = initialized;
    }

    @Override
    public Set<String> getScannedEntities() {
        return Collections.unmodifiableSet(scannedEntities);
    }

    @Override
    public void scanEntity(String entityId) {
        addKey(scannedEntities, entityId);
    }

    @Override
    public Set<String> getScannedItems() {
        return Collections.unmodifiableSet(scannedItems);
    }

    @Override
    public void scanItem(String itemId) {
        addKey(scannedItems, itemId);
    }

    @Override
    public Set<String> getScannedPhenomena() {
        return Collections.unmodifiableSet(scannedPhenomena);
    }

    @Override
    public void scanPhenomenon(String key) {
        addKey(scannedPhenomena, key);
    }

    @Override
    public Set<String> getCompletedResearch() {
        return Collections.unmodifiableSet(completedResearch);
    }

    @Override
    public boolean isResearchComplete(String key) {
        return key != null && completedResearch.contains(key);
    }

    @Override
    public void completeResearch(String key) {
        addKey(completedResearch, key);
    }

    @Override
    public void removeResearch(String key) {
        if (key != null) {
            completedResearch.remove(key);
        }
    }

    @Override
    public int getRunicCharge() {
        return runicCharge;
    }

    @Override
    public void setRunicCharge(int amount) {
        runicCharge = nonNegative(amount);
    }

    @Override
    public int getRunicChargeMax() {
        return runicChargeMax;
    }

    @Override
    public void setRunicChargeMax(int amount) {
        runicChargeMax = nonNegative(amount);
    }

    @Override
    public void reset() {
        warpPermanent = 0;
        warpSticky = 0;
        warpTemporary = 0;
        warpCounter = 0;
        runicCharge = 0;
        runicChargeMax = 0;
        initializedAspects = false;
        aspectPools.clear();
        scannedEntities.clear();
        scannedItems.clear();
        scannedPhenomena.clear();
        completedResearch.clear();
    }

    @Override
    public void copyFrom(IPlayerKnowledge source) {
        if (source == null) {
            reset();
            return;
        }
        deserializeNBT(source.serializeNBT());
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_WARP_PERM, warpPermanent);
        tag.putInt(TAG_WARP_STICKY, warpSticky);
        tag.putInt(TAG_WARP_TEMP, warpTemporary);
        tag.putInt(TAG_WARP_COUNTER, warpCounter);
        tag.putInt(TAG_RUNIC_CHARGE, runicCharge);
        tag.putInt(TAG_RUNIC_CHARGE_MAX, runicChargeMax);
        tag.putBoolean(TAG_INITIALIZED_ASPECTS, initializedAspects);
        tag.put(TAG_DISCOVERED_ASPECTS, writeAspectPools());
        tag.put(TAG_SCANNED_ENTITIES, writeStringSet(scannedEntities));
        tag.put(TAG_SCANNED_ITEMS, writeStringSet(scannedItems));
        tag.put(TAG_SCANNED_PHENOMENA, writeStringSet(scannedPhenomena));
        tag.put(TAG_RESEARCH_COMPLETE, writeStringSet(completedResearch));
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        reset();
        if (tag == null) {
            return;
        }
        warpPermanent = nonNegative(tag.getInt(TAG_WARP_PERM));
        warpSticky = nonNegative(tag.getInt(TAG_WARP_STICKY));
        warpTemporary = nonNegative(tag.getInt(TAG_WARP_TEMP));
        warpCounter = nonNegative(tag.getInt(TAG_WARP_COUNTER));
        runicCharge = nonNegative(tag.getInt(TAG_RUNIC_CHARGE));
        runicChargeMax = nonNegative(tag.getInt(TAG_RUNIC_CHARGE_MAX));
        initializedAspects = tag.getBoolean(TAG_INITIALIZED_ASPECTS);
        readAspectPools(tag.getList(TAG_DISCOVERED_ASPECTS, Tag.TAG_COMPOUND));
        readStringSet(tag.getList(TAG_SCANNED_ENTITIES, Tag.TAG_STRING), scannedEntities);
        readStringSet(tag.getList(TAG_SCANNED_ITEMS, Tag.TAG_STRING), scannedItems);
        readStringSet(tag.getList(TAG_SCANNED_PHENOMENA, Tag.TAG_STRING), scannedPhenomena);
        readStringSet(tag.getList(TAG_RESEARCH_COMPLETE, Tag.TAG_STRING), completedResearch);
    }

    private ListTag writeAspectPools() {
        ListTag list = new ListTag();
        for (Map.Entry<String, Integer> entry : new TreeMap<>(aspectPools).entrySet()) {
            CompoundTag aspect = new CompoundTag();
            aspect.putString("key", entry.getKey());
            aspect.putInt("amount", nonNegative(entry.getValue()));
            list.add(aspect);
        }
        return list;
    }

    private void readAspectPools(ListTag list) {
        for (int index = 0; index < list.size(); index++) {
            CompoundTag aspect = list.getCompound(index);
            String key = aspect.getString("key");
            if (isValidKey(key)) {
                aspectPools.put(key, nonNegative(aspect.getInt("amount")));
            }
        }
    }

    private static ListTag writeStringSet(Set<String> values) {
        ListTag list = new ListTag();
        for (String value : new TreeSet<>(values)) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    private static void readStringSet(ListTag list, Set<String> destination) {
        for (int index = 0; index < list.size(); index++) {
            addKey(destination, list.getString(index));
        }
    }

    private static void addKey(Set<String> destination, String key) {
        if (!isValidKey(key)) {
            return;
        }
        destination.add(key);
        if (key.startsWith("#")) {
            destination.remove("@" + key.substring(1));
        }
    }

    private static boolean isValidKey(String key) {
        return key != null && !key.isBlank();
    }

    private static int nonNegative(int value) {
        return Math.max(0, value);
    }

    private static int addClamped(int current, int delta) {
        long result = (long) current + delta;
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, result));
    }
}
