package thaumcraft.common.lib.research;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import thaumcraft.api.aspects.Aspect;

class AspectCombinationServiceTest {
    @Test
    void matchesCompoundComponentsInEitherOrder() {
        assertTrue(AspectCombinationService.componentsMatch(
                Aspect.LIFE, Aspect.WATER, Aspect.EARTH));
        assertTrue(AspectCombinationService.componentsMatch(
                Aspect.LIFE, Aspect.EARTH, Aspect.WATER));
    }

    @Test
    void rejectsComponentsThatDoNotProduceTheCompound() {
        assertFalse(AspectCombinationService.componentsMatch(
                Aspect.LIFE, Aspect.AIR, Aspect.FIRE));
    }

    @Test
    void resolvesEveryCompoundInTheLegacyGraph() {
        for (Aspect compound : Aspect.getCompoundAspects()) {
            Aspect[] components = compound.getComponents();
            assertSame(compound, AspectCombinationService.findResult(
                    components[0], components[1]));
            assertSame(compound, AspectCombinationService.findResult(
                    components[1], components[0]));
        }
    }
}
