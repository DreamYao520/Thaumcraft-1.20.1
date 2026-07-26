package thaumcraft.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import thaumcraft.common.Thaumcraft;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Thaumcraft.MODID);

    public static final RegistryObject<CreativeModeTab> THAUMCRAFT =
            TABS.register("thaumcraft", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.thaumcraft"))
                    .icon(() -> ModItems.THAUMONOMICON.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.THAUMONOMICON.get());
                        output.accept(ModItems.THAUMOMETER.get());
                        output.accept(ModItems.WAND.get());
                        output.accept(ModItems.FOCUS_FIRE.get());
                        output.accept(ModItems.FOCUS_FROST.get());
                        output.accept(ModItems.FOCUS_SHOCK.get());
                        output.accept(ModItems.FOCUS_EXCAVATION.get());
                        output.accept(ModItems.FOCUS_TRADE.get());
                        output.accept(ModItems.FOCUS_WARDING.get());
                        output.accept(ModItems.FOCUS_PORTABLE_HOLE.get());
                        output.accept(ModItems.FOCUS_PRIMAL.get());
                        output.accept(ModItems.FOCUS_POUCH.get());
                        output.accept(ModItems.VIS_AMULET.get());
                        output.accept(ModItems.GOGGLES.get());
                        for (var material :
                                thaumcraft.common.items.golems.GolemMaterial
                                        .values()) {
                            output.accept(
                                    ModItems.golemPlacer(material).get());
                        }
                        output.accept(ModBlocks.ARCANE_WORKBENCH.get());
                        output.accept(ModBlocks.CRUCIBLE.get());
                        output.accept(ModBlocks.RESEARCH_TABLE.get());
                        output.accept(ModBlocks.ARCANE_PEDESTAL.get());
                        output.accept(ModBlocks.INFUSION_MATRIX.get());
                        output.accept(ModBlocks.INFUSION_PILLAR.get());
                        output.accept(ModBlocks.ESSENTIA_JAR.get());
                        output.accept(ModBlocks.ALCHEMY_FURNACE.get());
                        output.accept(ModBlocks.ALEMBIC.get());
                        output.accept(ModBlocks.ESSENTIA_TUBE.get());
                        output.accept(ModBlocks.ESSENTIA_VALVE.get());
                        output.accept(ModBlocks.ESSENTIA_BUFFER.get());
                        output.accept(ModItems.ALUMENTUM.get());
                        output.accept(ModItems.NITOR.get());
                        output.accept(ModItems.THAUMIUM_INGOT.get());
                        output.accept(ModItems.TALLOW.get());
                        output.accept(ModItems.THAUMIUM_SWORD.get());
                        output.accept(ModItems.THAUMIUM_PICKAXE.get());
                        output.accept(ModItems.THAUMIUM_AXE.get());
                        output.accept(ModItems.THAUMIUM_SHOVEL.get());
                        output.accept(ModItems.THAUMIUM_HOE.get());
                        output.accept(ModItems.THAUMIUM_HELMET.get());
                        output.accept(ModItems.THAUMIUM_CHESTPLATE.get());
                        output.accept(ModItems.THAUMIUM_LEGGINGS.get());
                        output.accept(ModItems.THAUMIUM_BOOTS.get());
                        output.accept(ModItems.ELEMENTAL_SWORD.get());
                        output.accept(ModItems.ELEMENTAL_PICKAXE.get());
                        output.accept(ModItems.ELEMENTAL_AXE.get());
                        output.accept(ModItems.ELEMENTAL_SHOVEL.get());
                        output.accept(ModItems.ELEMENTAL_HOE.get());
                        output.accept(ModItems.TRAVELLER_BOOTS.get());
                        output.accept(ModItems.RUNIC_RING_LESSER.get());
                        output.accept(ModItems.RUNIC_RING.get());
                        output.accept(ModItems.RUNIC_RING_CHARGED.get());
                        output.accept(ModItems.RUNIC_RING_REGEN.get());
                        output.accept(ModItems.RUNIC_AMULET.get());
                        output.accept(ModItems.RUNIC_AMULET_EMERGENCY.get());
                        output.accept(ModItems.RUNIC_GIRDLE.get());
                        output.accept(ModItems.RUNIC_GIRDLE_KINETIC.get());
                        output.accept(ModItems.QUICKSILVER.get());
                        output.accept(ModItems.AMBER.get());
                        output.accept(ModItems.ENCHANTED_FABRIC.get());
                        output.accept(ModItems.FILTER.get());
                        output.accept(ModItems.KNOWLEDGE_FRAGMENT.get());
                        output.accept(ModItems.MIRRORED_GLASS.get());
                        output.accept(ModItems.TAINT_SLIME.get());
                        output.accept(ModItems.TAINT_TENDRIL.get());
                        output.accept(ModItems.JAR_LABEL.get());
                        output.accept(ModItems.SALIS_MUNDUS.get());
                        output.accept(ModItems.PRIMAL_CHARM.get());
                        output.accept(ModItems.BALANCED_SHARD.get());
                        output.accept(ModItems.WISP_ESSENCE.get());
                        output.accept(ModItems.VOID_INGOT.get());
                        output.accept(ModItems.VOID_SWORD.get());
                        output.accept(ModItems.VOID_PICKAXE.get());
                        output.accept(ModItems.VOID_AXE.get());
                        output.accept(ModItems.VOID_SHOVEL.get());
                        output.accept(ModItems.VOID_HOE.get());
                        output.accept(ModItems.VOID_HELMET.get());
                        output.accept(ModItems.VOID_CHESTPLATE.get());
                        output.accept(ModItems.VOID_LEGGINGS.get());
                        output.accept(ModItems.VOID_BOOTS.get());
                        output.accept(ModItems.VOID_SEED.get());
                        output.accept(ModItems.GOLD_COIN.get());
                        output.accept(ModItems.PRIMORDIAL_PEARL.get());
                        output.accept(ModItems.INKWELL.get());
                        output.accept(ModItems.BLANK_RING.get());
                        output.accept(ModItems.BLANK_AMULET.get());
                        output.accept(ModItems.BLANK_GIRDLE.get());
                        output.accept(ModItems.ESSENTIA_PHIAL.get());
                        for (var aspect : thaumcraft.api.aspects.Aspect.values()) {
                            output.accept(thaumcraft.common.items.ItemEssence.create(aspect, 8));
                        }
                        output.accept(ModItems.AIR_SHARD.get());
                        output.accept(ModItems.FIRE_SHARD.get());
                        output.accept(ModItems.WATER_SHARD.get());
                        output.accept(ModItems.EARTH_SHARD.get());
                        output.accept(ModItems.ORDER_SHARD.get());
                        output.accept(ModItems.ENTROPY_SHARD.get());
                        output.accept(ModBlocks.INFUSED_ORE_AIR.get());
                        output.accept(ModBlocks.INFUSED_ORE_FIRE.get());
                        output.accept(ModBlocks.INFUSED_ORE_WATER.get());
                        output.accept(ModBlocks.INFUSED_ORE_EARTH.get());
                        output.accept(ModBlocks.INFUSED_ORE_ORDER.get());
                        output.accept(ModBlocks.INFUSED_ORE_ENTROPY.get());
                        output.accept(ModBlocks.GREATWOOD_LOG.get());
                        output.accept(ModBlocks.SILVERWOOD_LOG.get());
                        output.accept(ModBlocks.GREATWOOD_PLANKS.get());
                        output.accept(ModBlocks.SILVERWOOD_PLANKS.get());
                        output.accept(ModBlocks.GREATWOOD_LEAVES.get());
                        output.accept(ModBlocks.SILVERWOOD_LEAVES.get());
                        output.accept(ModBlocks.GREATWOOD_SAPLING.get());
                        output.accept(ModBlocks.SILVERWOOD_SAPLING.get());
                        output.accept(ModBlocks.SHIMMERLEAF.get());
                        output.accept(ModBlocks.CINDERPEARL.get());
                        output.accept(ModBlocks.TAINT_FIBROUS.get());
                        output.accept(ModBlocks.TAINT_SOIL.get());
                        output.accept(ModBlocks.TAINT_CRUSTED.get());
                        output.accept(ModBlocks.TAINT_FIBRES.get());
                        output.accept(ModBlocks.ELDRITCH_STONE.get());
                        output.accept(ModBlocks.ELDRITCH_GLYPH.get());
                        output.accept(ModBlocks.ELDRITCH_PORTAL.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}
