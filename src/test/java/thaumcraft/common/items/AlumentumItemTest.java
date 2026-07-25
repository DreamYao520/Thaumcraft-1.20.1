package thaumcraft.common.items;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import thaumcraft.common.entities.projectile.EntityAlumentum;

class AlumentumItemTest {
    @Test
    void preservesLegacyFuelAndExplosionStrength() {
        assertEquals(6400, AlumentumItem.FUEL_TICKS);
        assertEquals(1.66F, EntityAlumentum.EXPLOSION_RADIUS);
    }
}
