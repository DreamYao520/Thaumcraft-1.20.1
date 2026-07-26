package thaumcraft.common.world;

import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import thaumcraft.common.Thaumcraft;

public final class MagicalTreeGrower extends AbstractTreeGrower {
    public static final ResourceKey<ConfiguredFeature<?, ?>> GREATWOOD =
            key("greatwood_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERWOOD =
            key("silverwood_tree");

    private final ResourceKey<ConfiguredFeature<?, ?>> feature;

    public MagicalTreeGrower(ResourceKey<ConfiguredFeature<?, ?>> feature) {
        this.feature = feature;
    }

    @Nullable
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(
            RandomSource random,
            boolean hasFlowers) {
        return feature;
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String path) {
        return ResourceKey.create(
                Registries.CONFIGURED_FEATURE,
                new ResourceLocation(Thaumcraft.MODID, path));
    }
}
