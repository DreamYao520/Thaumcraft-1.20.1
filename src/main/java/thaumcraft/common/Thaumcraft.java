package thaumcraft.common;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraft.core.Position;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.slf4j.Logger;
import thaumcraft.common.entities.projectile.EntityAlumentum;
import thaumcraft.common.network.ThaumcraftNetwork;
import thaumcraft.common.registry.ModCreativeTabs;
import thaumcraft.common.registry.ModBlocks;
import thaumcraft.common.registry.ModItems;
import thaumcraft.common.registry.ModSounds;
import thaumcraft.common.registry.ModBlockEntities;
import thaumcraft.common.registry.ModMenuTypes;
import thaumcraft.common.registry.ModEntities;
import thaumcraft.common.registry.ModFeatures;
import thaumcraft.common.lib.events.RunicShieldEvents;
import thaumcraft.common.world.MagicalForestRegion;
import thaumcraft.common.world.TaintRegion;
import thaumcraft.common.config.ThaumcraftConfig;
import thaumcraft.common.registry.ModEntityAttributes;
import terrablender.api.Regions;

@Mod(Thaumcraft.MODID)
public final class Thaumcraft {
    public static final String MODID = "thaumcraft";
    public static final String NAME = "Thaumcraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Thaumcraft(FMLJavaModLoadingContext context) {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON, ThaumcraftConfig.SPEC);
        IEventBus modEventBus = context.getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModEntities.register(modEventBus);
        ModSounds.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ThaumcraftNetwork.registerPackets();
            ModEntityAttributes.registerSpawnPlacements();
            RunicShieldEvents.registerCurios();
            Regions.register(new MagicalForestRegion(
                    new net.minecraft.resources.ResourceLocation(
                            MODID, "magical_forest"),
                    5));
            Regions.register(new TaintRegion(
                    new net.minecraft.resources.ResourceLocation(
                            MODID, "taint"),
                    2));
            DispenserBlock.registerBehavior(
                    ModItems.ALUMENTUM.get(),
                    new AbstractProjectileDispenseBehavior() {
                        @Override
                        protected Projectile getProjectile(
                                Level level, Position position,
                                ItemStack stack) {
                            EntityAlumentum projectile =
                                    new EntityAlumentum(
                                            level, position.x(),
                                            position.y(), position.z());
                            projectile.setItem(stack);
                            return projectile;
                        }

                        @Override
                        protected float getPower() {
                            return 0.75F;
                        }

                        @Override
                        protected void playSound(BlockSource source) {
                            source.getLevel().levelEvent(
                                    1009, source.getPos(), 0);
                        }
                    });
        });
        LOGGER.info("{} 1.20.1 migration baseline initialized", NAME);
    }
}
