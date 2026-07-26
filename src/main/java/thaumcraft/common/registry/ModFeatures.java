package thaumcraft.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.world.OuterLandsMazeFeature;
import thaumcraft.common.world.TaintSurfaceFeature;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, Thaumcraft.MODID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>>
            OUTER_LANDS_MAZE = FEATURES.register(
                    "outer_lands_maze",
                    () -> new OuterLandsMazeFeature(
                            NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>>
            TAINT_SURFACE = FEATURES.register(
                    "taint_surface",
                    () -> new TaintSurfaceFeature(
                            NoneFeatureConfiguration.CODEC));

    private ModFeatures() {
    }

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
    }
}
