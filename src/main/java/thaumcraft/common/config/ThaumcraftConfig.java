package thaumcraft.common.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ThaumcraftConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue TAINT_SPREAD_RATE;
    public static final ForgeConfigSpec.BooleanValue TAINT_FROM_FLUX;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("general");
        TAINT_SPREAD_RATE = builder
                .comment("Higher values slow taint spread; 0 disables it.")
                .defineInRange("biome_taint_spread", 200, 0, 10000);
        TAINT_FROM_FLUX = builder
                .comment("Allows concentrated flux goo to corrupt its biome.")
                .define("biome_taint_from_flux", true);
        builder.pop();
        SPEC = builder.build();
    }

    private ThaumcraftConfig() {
    }
}
