package thaumcraft.common.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import thaumcraft.common.Thaumcraft;

public final class ModDimensions {
    public static final ResourceLocation OUTER_LANDS_ID =
            new ResourceLocation(Thaumcraft.MODID, "outer_lands");
    public static final ResourceKey<Level> OUTER_LANDS =
            ResourceKey.create(Registries.DIMENSION, OUTER_LANDS_ID);
    public static final ResourceKey<DimensionType> OUTER_LANDS_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, OUTER_LANDS_ID);

    private ModDimensions() {
    }
}
