package thaumcraft.common.items.wands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

class ItemWandCastingTest {
    @Test
    void clampsStoredVisAndReportsRemainder() {
        CompoundTag wand = new CompoundTag();

        assertEquals(500, WandVisStorage.add(
                wand, Aspect.AIR, 3000, ItemWandCasting.CAPACITY, true));
        assertEquals(ItemWandCasting.CAPACITY,
                WandVisStorage.get(wand, Aspect.AIR));
    }

    @Test
    void checksThenAtomicallyConsumesPrimalVis() {
        CompoundTag wand = new CompoundTag();
        WandVisStorage.set(
                wand, Aspect.AIR, 500, ItemWandCasting.CAPACITY);
        AspectList cost = new AspectList()
                .add(Aspect.AIR, 5)
                .add(Aspect.EARTH, 1);

        assertFalse(WandVisStorage.consume(wand, cost, 100, true));
        assertEquals(500, WandVisStorage.get(wand, Aspect.AIR));
        WandVisStorage.set(
                wand, Aspect.EARTH, 100, ItemWandCasting.CAPACITY);
        assertTrue(WandVisStorage.consume(wand, cost, 100, true));
        assertEquals(0, WandVisStorage.get(wand, Aspect.AIR));
        assertEquals(0, WandVisStorage.get(wand, Aspect.EARTH));
    }

    @Test
    void consumesHundredthVisUnitsForRunicRecharge() {
        CompoundTag wand = new CompoundTag();
        WandVisStorage.set(
                wand, Aspect.AIR, 125, ItemWandCasting.CAPACITY);
        WandVisStorage.set(
                wand, Aspect.EARTH, 75, ItemWandCasting.CAPACITY);
        AspectList cost = new AspectList()
                .add(Aspect.AIR, 50)
                .add(Aspect.EARTH, 50);

        assertTrue(WandVisStorage.consume(wand, cost, 1, true));
        assertEquals(75, WandVisStorage.get(wand, Aspect.AIR));
        assertEquals(25, WandVisStorage.get(wand, Aspect.EARTH));
    }
}
