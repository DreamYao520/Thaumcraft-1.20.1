package thaumcraft.common.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import thaumcraft.common.Thaumcraft;

public final class ModBiomes {
    public static final ResourceKey<Biome> MAGICAL_FOREST =
            key("biome_magical_forest");
    public static final ResourceKey<Biome> TAINT =
            key("biome_taint");
    public static final ResourceKey<Biome> EERIE =
            key("biome_eerie");
    public static final ResourceKey<Biome> ELDRITCH =
            key("biome_eldritch");

    private ModBiomes() {
    }

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(
                Registries.BIOME,
                new ResourceLocation(Thaumcraft.MODID, name));
    }
}
