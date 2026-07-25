package thaumcraft.common.lib.events;

public final class RunicShieldMath {
    private RunicShieldMath() {
    }

    public static int clampCharge(int charge, int maximum) {
        return Math.max(0, Math.min(charge, Math.max(0, maximum)));
    }

    public static Absorption absorb(int charge, float damage) {
        int safeCharge = Math.max(0, charge);
        float safeDamage = Math.max(0.0F, damage);
        if (safeCharge == 0 || safeDamage == 0.0F) {
            return new Absorption(safeCharge, safeDamage);
        }
        if (safeCharge > safeDamage) {
            return new Absorption(
                    Math.max(0, (int) (safeCharge - safeDamage)), 0.0F);
        }
        return new Absorption(0, safeDamage - safeCharge);
    }

    public record Absorption(int charge, float damage) {
    }
}
