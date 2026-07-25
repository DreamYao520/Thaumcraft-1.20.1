package thaumcraft.api.aspects;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Mutable collection of aspect amounts with the legacy NBT contract.
 */
public final class AspectList {
    private final LinkedHashMap<Aspect, Integer> aspects = new LinkedHashMap<>();

    public AspectList copy() {
        AspectList copy = new AspectList();
        copy.aspects.putAll(aspects);
        return copy;
    }

    public int size() {
        return aspects.size();
    }

    public int visSize() {
        return aspects.values().stream().mapToInt(Integer::intValue).sum();
    }

    public Aspect[] getAspects() {
        return aspects.keySet().toArray(Aspect[]::new);
    }

    public Aspect[] getPrimalAspects() {
        return aspects.keySet().stream()
                .filter(Aspect::isPrimal)
                .toArray(Aspect[]::new);
    }

    public Aspect[] getAspectsSorted() {
        return aspects.keySet().stream()
                .sorted(Comparator.comparing(Aspect::getTag))
                .toArray(Aspect[]::new);
    }

    public Aspect[] getAspectsSortedAmount() {
        return aspects.entrySet().stream()
                .sorted(Map.Entry.<Aspect, Integer>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .toArray(Aspect[]::new);
    }

    public Aspect[] getAspectsSortedByAmount() {
        return getAspectsSortedAmount();
    }

    public int getAmount(Aspect aspect) {
        return aspect == null ? 0 : aspects.getOrDefault(aspect, 0);
    }

    public boolean reduce(Aspect aspect, int amount) {
        if (aspect == null || amount < 0 || getAmount(aspect) < amount) {
            return false;
        }
        aspects.put(aspect, getAmount(aspect) - amount);
        return true;
    }

    public AspectList remove(Aspect aspect, int amount) {
        if (aspect == null || amount < 0) {
            return this;
        }
        int remainder = getAmount(aspect) - amount;
        if (remainder <= 0) {
            aspects.remove(aspect);
        } else {
            aspects.put(aspect, remainder);
        }
        return this;
    }

    public AspectList remove(Aspect aspect) {
        if (aspect != null) {
            aspects.remove(aspect);
        }
        return this;
    }

    public AspectList add(Aspect aspect, int amount) {
        if (aspect != null && amount > 0) {
            aspects.merge(aspect, amount, Integer::sum);
        }
        return this;
    }

    public AspectList merge(Aspect aspect, int amount) {
        if (aspect != null && amount > 0) {
            aspects.merge(aspect, amount, Math::max);
        }
        return this;
    }

    public AspectList add(AspectList other) {
        other.aspects.forEach(this::add);
        return this;
    }

    public AspectList merge(AspectList other) {
        other.aspects.forEach(this::merge);
        return this;
    }

    public void readFromNBT(CompoundTag tag) {
        readFromNBT(tag, "Aspects");
    }

    public void readFromNBT(CompoundTag tag, String label) {
        aspects.clear();
        ListTag entries = tag.getList(label, Tag.TAG_COMPOUND);
        for (Tag entry : entries) {
            CompoundTag aspectTag = (CompoundTag) entry;
            Aspect aspect = Aspect.getAspect(aspectTag.getString("key"));
            int amount = aspectTag.getInt("amount");
            if (aspect != null && amount > 0) {
                add(aspect, amount);
            }
        }
    }

    public void writeToNBT(CompoundTag tag) {
        writeToNBT(tag, "Aspects");
    }

    public void writeToNBT(CompoundTag tag, String label) {
        ListTag entries = new ListTag();
        for (Aspect aspect : getAspectsSorted()) {
            CompoundTag aspectTag = new CompoundTag();
            aspectTag.putString("key", aspect.getTag());
            aspectTag.putInt("amount", getAmount(aspect));
            entries.add(aspectTag);
        }
        tag.put(label, entries);
    }
}
