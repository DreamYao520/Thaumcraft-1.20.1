package thaumcraft.common.lib.events;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RunicShieldMathTest {
    @Test
    void clampsChargeToEquipmentMaximum() {
        assertEquals(0, RunicShieldMath.clampCharge(-2, 10));
        assertEquals(6, RunicShieldMath.clampCharge(6, 10));
        assertEquals(10, RunicShieldMath.clampCharge(14, 10));
        assertEquals(0, RunicShieldMath.clampCharge(4, -1));
    }

    @Test
    void absorbsDamageBeforeHealth() {
        RunicShieldMath.Absorption partial =
                RunicShieldMath.absorb(10, 3.5F);
        assertEquals(6, partial.charge());
        assertEquals(0.0F, partial.damage());

        RunicShieldMath.Absorption broken =
                RunicShieldMath.absorb(3, 5.5F);
        assertEquals(0, broken.charge());
        assertEquals(2.5F, broken.damage());
    }

    @Test
    void leavesDamageAloneWithoutCharge() {
        RunicShieldMath.Absorption result =
                RunicShieldMath.absorb(0, 4.0F);
        assertEquals(0, result.charge());
        assertEquals(4.0F, result.damage());
    }
}
