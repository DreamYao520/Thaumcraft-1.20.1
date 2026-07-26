package thaumcraft.common.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import thaumcraft.common.tiles.*;

class ElementalEquipmentTest {
    @Test
    void preservesCoreLegacyCapacitiesAndTierStats() {
        assertEquals(50, TileAlchemyFurnace.CAPACITY);
        assertEquals(32, TileAlembic.CAPACITY);
        assertEquals(8, TileEssentiaBuffer.CAPACITY);
    }
}
