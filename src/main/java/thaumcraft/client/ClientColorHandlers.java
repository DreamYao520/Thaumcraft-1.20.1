package thaumcraft.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import thaumcraft.client.gui.ArcaneWorkbenchScreen;
import thaumcraft.common.registry.ModMenuTypes;
import thaumcraft.client.gui.ResearchTableScreen;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.blocks.InfusedOreBlock;
import thaumcraft.common.items.PrimalShardItem;
import thaumcraft.common.registry.ModBlocks;
import thaumcraft.common.registry.ModItems;
import thaumcraft.common.registry.ModEntities;
import thaumcraft.common.items.ItemEssence;
import thaumcraft.client.renderers.TilePedestalRenderer;
import thaumcraft.client.renderers.entity.TaintedMobRenderers;
import thaumcraft.common.items.ItemWispEssence;
import thaumcraft.client.renderers.entity.ThaumcraftGolemRenderer;

@Mod.EventBusSubscriber(
        modid = Thaumcraft.MODID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class ClientColorHandlers {
    private ClientColorHandlers() {
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.AIRY_NODE.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.NITOR.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.FLUX_GOO.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.FLUX_GAS.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.ESSENTIA_JAR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.GREATWOOD_LEAVES.get(), RenderType.cutoutMipped());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.SILVERWOOD_LEAVES.get(), RenderType.cutoutMipped());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.GREATWOOD_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.SILVERWOOD_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.SHIMMERLEAF.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.CINDERPEARL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.ELDRITCH_PORTAL.get(), RenderType.translucent());
            MenuScreens.register(
                    ModMenuTypes.ARCANE_WORKBENCH.get(),
                    ArcaneWorkbenchScreen::new);
            MenuScreens.register(
                    ModMenuTypes.RESEARCH_TABLE.get(),
                    ResearchTableScreen::new);
        });
    }

    @SubscribeEvent
    public static void registerEntityRenderers(
            EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModEntities.ALUMENTUM.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(
                ModEntities.PRIMAL_ORB.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(
                ModEntities.WISP.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(
                ModEntities.THAUMIC_SLIME.get(),
                TaintedMobRenderers.ThaumicSlime::new);
        event.registerEntityRenderer(
                ModEntities.TAINT_SPIDER.get(),
                TaintedMobRenderers.TaintSpider::new);
        event.registerEntityRenderer(
                ModEntities.TAINTED_CREEPER.get(),
                TaintedMobRenderers.TaintedCreeper::new);
        event.registerEntityRenderer(
                ModEntities.TAINTED_COW.get(),
                TaintedMobRenderers.TaintedCow::new);
        event.registerEntityRenderer(
                ModEntities.TAINTED_PIG.get(),
                TaintedMobRenderers.TaintedPig::new);
        event.registerEntityRenderer(
                ModEntities.TAINTED_SHEEP.get(),
                TaintedMobRenderers.TaintedSheep::new);
        event.registerEntityRenderer(
                ModEntities.TAINTED_CHICKEN.get(),
                TaintedMobRenderers.TaintedChicken::new);
        event.registerEntityRenderer(
                ModEntities.GOLEM.get(),
                ThaumcraftGolemRenderer::new);
        event.registerBlockEntityRenderer(
                thaumcraft.common.registry.ModBlockEntities.PEDESTAL.get(),
                TilePedestalRenderer::new);
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                (state, level, pos, tintIndex) -> tintIndex == 0
                        ? ((InfusedOreBlock) state.getBlock()).getAspectColor()
                        : 0xFFFFFF,
                ModBlocks.INFUSED_ORE_AIR.get(),
                ModBlocks.INFUSED_ORE_FIRE.get(),
                ModBlocks.INFUSED_ORE_WATER.get(),
                ModBlocks.INFUSED_ORE_EARTH.get(),
                ModBlocks.INFUSED_ORE_ORDER.get(),
                ModBlocks.INFUSED_ORE_ENTROPY.get());
        event.register(
                (state, level, pos, tintIndex) ->
                        tintIndex == 0 && level != null && pos != null
                                ? BiomeColors.getAverageWaterColor(level, pos)
                                : 0x3F76E4,
                ModBlocks.CRUCIBLE.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                (stack, tintIndex) -> tintIndex == 0
                        ? ((PrimalShardItem) stack.getItem()).getAspect().getColor()
                        : 0xFFFFFF,
                ModItems.AIR_SHARD.get(),
                ModItems.FIRE_SHARD.get(),
                ModItems.WATER_SHARD.get(),
                ModItems.EARTH_SHARD.get(),
                ModItems.ORDER_SHARD.get(),
                ModItems.ENTROPY_SHARD.get());
        event.register(
                (stack, tintIndex) -> tintIndex == 0
                        ? ((InfusedOreBlock) ((net.minecraft.world.item.BlockItem)
                                stack.getItem()).getBlock()).getAspectColor()
                        : 0xFFFFFF,
                ModBlocks.INFUSED_ORE_AIR.get(),
                ModBlocks.INFUSED_ORE_FIRE.get(),
                ModBlocks.INFUSED_ORE_WATER.get(),
                ModBlocks.INFUSED_ORE_EARTH.get(),
                ModBlocks.INFUSED_ORE_ORDER.get(),
                ModBlocks.INFUSED_ORE_ENTROPY.get());
        event.register(
                (stack, tintIndex) -> {
                    if (tintIndex == 0) return 0xFFFFFF;
                    var aspect = ItemEssence.getAspect(stack);
                    return aspect == null ? 0xFFFFFF : aspect.getColor();
                },
                ModItems.ESSENTIA_PHIAL.get());
        event.register(
                (stack, tintIndex) -> {
                    var aspect = ItemWispEssence.getAspect(stack);
                    return aspect == null ? 0xFFFFFF : aspect.getColor();
                },
                ModItems.WISP_ESSENCE.get());
    }
}
