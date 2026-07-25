package thaumcraft.api.aspects;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

class AspectTest {
    @Test
    void registersCompleteLegacyAspectGraph() {
        assertEquals(48, Aspect.values().size());
        assertEquals(6, Aspect.getPrimalAspects().size());
        assertEquals(42, Aspect.getCompoundAspects().size());
        assertTrue(Aspect.AIR.isPrimal());
        assertFalse(Aspect.MAGIC.isPrimal());
        assertArrayEquals(new Aspect[] {Aspect.VOID, Aspect.ENERGY}, Aspect.MAGIC.getComponents());
        assertEquals("thaumcraft:textures/aspects/praecantatio.png",
                Aspect.MAGIC.getImage().toString());
    }

    @Test
    void resolvesLegacyAndTc6AliasesWithoutChangingPersistentTags() {
        assertSame(Aspect.MAGIC, Aspect.getAspect("alkimia"));
        assertSame(Aspect.WEAPON, Aspect.getAspect("aversio"));
        assertSame(Aspect.ARMOR, Aspect.getAspect("praemunio"));
        assertSame(Aspect.GREED, Aspect.getAspect("desiderium"));
        assertSame(Aspect.TAINT, Aspect.FLUX);
        assertSame(Aspect.MAGIC, Aspect.ALCHEMY);
        assertNull(Aspect.getAspect("missing"));
    }

    @Test
    void aspectListPreservesLegacyNbtShapeAndIgnoresUnknownEntries() {
        AspectList source = new AspectList()
                .add(Aspect.FIRE, 3)
                .add(Aspect.AIR, 2)
                .merge(Aspect.FIRE, 2);
        CompoundTag tag = new CompoundTag();
        source.writeToNBT(tag);

        AspectList restored = new AspectList();
        restored.readFromNBT(tag);

        assertEquals(5, restored.visSize());
        assertEquals(3, restored.getAmount(Aspect.FIRE));
        assertEquals(2, restored.getAmount(Aspect.AIR));
        assertArrayEquals(new Aspect[] {Aspect.AIR, Aspect.FIRE}, restored.getAspectsSorted());
        assertTrue(restored.reduce(Aspect.FIRE, 3));
        assertEquals(0, restored.getAmount(Aspect.FIRE));
    }
}
