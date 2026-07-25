package thaumcraft.common.items.wands;

import net.minecraft.nbt.CompoundTag;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

final class WandVisStorage {
    private WandVisStorage() {
    }

    static int get(CompoundTag tag, Aspect aspect) {
        return tag == null ? 0 : tag.getInt(aspect.getTag());
    }

    static void set(
            CompoundTag tag, Aspect aspect, int amount, int capacity) {
        tag.putInt(
                aspect.getTag(),
                Math.max(0, Math.min(capacity, amount)));
    }

    static int add(
            CompoundTag tag, Aspect aspect, int amount,
            int capacity, boolean apply) {
        if (aspect == null || !aspect.isPrimal() || amount <= 0) {
            return amount;
        }
        int accepted = Math.min(amount, capacity - get(tag, aspect));
        if (apply && accepted > 0) {
            set(tag, aspect, get(tag, aspect) + accepted, capacity);
        }
        return amount - accepted;
    }

    static boolean consume(
            CompoundTag tag, AspectList cost, int multiplier, boolean apply) {
        for (Aspect aspect : cost.getAspects()) {
            if (get(tag, aspect) < cost.getAmount(aspect) * multiplier) {
                return false;
            }
        }
        if (apply) {
            for (Aspect aspect : cost.getAspects()) {
                set(tag, aspect,
                        get(tag, aspect) - cost.getAmount(aspect) * multiplier,
                        ItemWandCasting.CAPACITY);
            }
        }
        return true;
    }
}
