package thaumcraft.common.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.blocks.InfusedOreBlock;
import thaumcraft.common.blocks.BlockAiryNode;
import thaumcraft.common.blocks.BlockArcaneWorkbench;
import thaumcraft.common.blocks.BlockCrucible;
import thaumcraft.common.blocks.BlockNitor;
import thaumcraft.common.blocks.BlockResearchTable;
import thaumcraft.common.blocks.BlockFluxGoo;
import thaumcraft.common.blocks.BlockFluxGas;
import thaumcraft.common.blocks.BlockPedestal;
import thaumcraft.common.blocks.BlockInfusionMatrix;
import thaumcraft.common.blocks.BlockEssentiaJar;
import thaumcraft.common.blocks.BlockAlchemyFurnace;
import thaumcraft.common.blocks.BlockAlembic;
import thaumcraft.common.blocks.BlockEssentiaValve;
import thaumcraft.common.blocks.BlockEssentiaBuffer;
import thaumcraft.common.blocks.MagicalPlantBlock;
import thaumcraft.common.blocks.BlockEldritchPortal;
import thaumcraft.common.blocks.BlockTaint;
import thaumcraft.common.blocks.BlockTaintFibres;
import thaumcraft.common.blocks.BlockTaint.Kind;
import thaumcraft.common.blocks.BlockPortableHole;
import thaumcraft.common.world.MagicalTreeGrower;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Thaumcraft.MODID);

    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_AIR =
            infusedOre("blockcustomore_air", Aspect.AIR);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_FIRE =
            infusedOre("blockcustomore_fire", Aspect.FIRE);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_WATER =
            infusedOre("blockcustomore_water", Aspect.WATER);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_EARTH =
            infusedOre("blockcustomore_earth", Aspect.EARTH);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_ORDER =
            infusedOre("blockcustomore_order", Aspect.ORDER);
    public static final RegistryObject<InfusedOreBlock> INFUSED_ORE_ENTROPY =
            infusedOre("blockcustomore_entropy", Aspect.ENTROPY);
    public static final RegistryObject<BlockAiryNode> AIRY_NODE =
            BLOCKS.register("blockairy_node",
                    () -> new BlockAiryNode(Block.Properties.of()
                            .noCollission()
                            .noOcclusion()
                            .lightLevel(state -> 7)
                            .strength(-1.0F, 3600000.0F)));
    public static final RegistryObject<BlockArcaneWorkbench> ARCANE_WORKBENCH =
            registerWithItem("blocktable_arcane",
                    () -> new BlockArcaneWorkbench(Block.Properties.of()
                            .strength(2.5F)
                            .requiresCorrectToolForDrops()));
    public static final RegistryObject<BlockCrucible> CRUCIBLE =
            registerWithItem("blockmetaldevice_crucible",
                    () -> new BlockCrucible(Block.Properties.of()
                            .strength(3.0F)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()));
    public static final RegistryObject<BlockNitor> NITOR =
            BLOCKS.register("blockairy_nitor",
                    () -> new BlockNitor(Block.Properties.of()
                            .noCollission()
                            .noOcclusion()
                            .lightLevel(state -> 15)
                            .strength(0.1F)));
    public static final RegistryObject<BlockResearchTable> RESEARCH_TABLE =
            registerWithItem("blocktable_research",
                    () -> new BlockResearchTable(Block.Properties.of()
                            .strength(2.5F)
                            .noOcclusion()
                            .requiresCorrectToolForDrops()));
    public static final RegistryObject<BlockFluxGoo> FLUX_GOO =
            BLOCKS.register("blockfluxgoo",
                    () -> new BlockFluxGoo(Block.Properties.of()
                            .replaceable()
                            .noCollission()
                            .noOcclusion()
                            .randomTicks()
                            .strength(0.0F)));
    public static final RegistryObject<BlockFluxGas> FLUX_GAS =
            BLOCKS.register("blockfluxgas",
                    () -> new BlockFluxGas(Block.Properties.of()
                            .replaceable()
                            .noCollission()
                            .noOcclusion()
                            .randomTicks()
                            .strength(0.0F)));
    public static final RegistryObject<BlockPortableHole> PORTABLE_HOLE =
            BLOCKS.register("blockhole",
                    () -> new BlockPortableHole(Block.Properties.of()
                            .noCollission().noOcclusion()
                            .strength(-1.0F, 3600000.0F)));
    // TC4 blockTaint metadata 0, 1 and 2 are explicit modern registry entries.
    public static final RegistryObject<BlockTaint> TAINT_FIBROUS =
            registerWithItem("blocktaint",
                    () -> new BlockTaint(
                            Block.Properties.copy(Blocks.MYCELIUM)
                                    .randomTicks().strength(0.5F),
                            Kind.FIBROUS));
    public static final RegistryObject<BlockTaint> TAINT_SOIL =
            registerWithItem("blocktaint_soil",
                    () -> new BlockTaint(
                            Block.Properties.copy(Blocks.DIRT)
                                    .randomTicks().strength(0.5F),
                            Kind.SOIL));
    public static final RegistryObject<BlockTaint> TAINT_CRUSTED =
            registerWithItem("blocktaint_crusted",
                    () -> new BlockTaint(
                            Block.Properties.copy(Blocks.STONE)
                                    .strength(2.0F), Kind.CRUSTED));
    public static final RegistryObject<BlockTaintFibres> TAINT_FIBRES =
            registerWithItem("blocktaintfibres",
                    () -> new BlockTaintFibres(Block.Properties.of()
                            .replaceable().noCollission().noOcclusion()
                            .randomTicks().strength(0.0F)));
    public static final RegistryObject<BlockPedestal> ARCANE_PEDESTAL =
            registerWithItem("blockstone_device_pedestal",
                    () -> new BlockPedestal(Block.Properties.of()
                            .strength(2.0F).noOcclusion()
                            .requiresCorrectToolForDrops()));
    public static final RegistryObject<BlockInfusionMatrix> INFUSION_MATRIX =
            registerWithItem("blockstone_device_matrix",
                    () -> new BlockInfusionMatrix(Block.Properties.of()
                            .strength(3.0F).noOcclusion()
                            .lightLevel(state -> state.getValue(
                                    BlockInfusionMatrix.ACTIVE) ? 7 : 0)
                            .requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> INFUSION_PILLAR =
            registerWithItem("blockstone_device_pillar",
                    () -> new Block(Block.Properties.of()
                            .strength(2.5F).requiresCorrectToolForDrops()));
    public static final RegistryObject<BlockEssentiaJar> ESSENTIA_JAR =
            registerWithItem("blockjar",
                    () -> new BlockEssentiaJar(Block.Properties.of()
                            .strength(1.0F).noOcclusion()));
    public static final RegistryObject<BlockAlchemyFurnace> ALCHEMY_FURNACE =
            registerWithItem("blockstone_device_alchemy_furnace",
                    () -> new BlockAlchemyFurnace(Block.Properties.of()
                            .strength(3.0F).requiresCorrectToolForDrops()
                            .lightLevel(state -> state.getValue(
                                    BlockAlchemyFurnace.LIT) ? 13 : 0)));
    public static final RegistryObject<BlockAlembic> ALEMBIC =
            registerWithItem("blockmetaldevice_alembic",
                    () -> new BlockAlembic(Block.Properties.of()
                            .strength(2.5F).noOcclusion()
                            .requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> ESSENTIA_TUBE =
            registerWithItem("blocktube",
                    () -> new Block(Block.Properties.of()
                            .strength(1.0F).noOcclusion()));
    public static final RegistryObject<BlockEssentiaValve> ESSENTIA_VALVE =
            registerWithItem("blocktube_valve",
                    () -> new BlockEssentiaValve(Block.Properties.of()
                            .strength(1.0F).noOcclusion()));
    public static final RegistryObject<BlockEssentiaBuffer> ESSENTIA_BUFFER =
            registerWithItem("blocktube_buffer",
                    () -> new BlockEssentiaBuffer(Block.Properties.of()
                            .strength(1.5F).noOcclusion()));
    public static final RegistryObject<RotatedPillarBlock> GREATWOOD_LOG =
            registerWithItem("blockmagical_log_greatwood",
                    () -> new RotatedPillarBlock(
                            Block.Properties.copy(Blocks.OAK_LOG)));
    public static final RegistryObject<RotatedPillarBlock> SILVERWOOD_LOG =
            registerWithItem("blockmagical_log_silverwood",
                    () -> new RotatedPillarBlock(
                            Block.Properties.copy(Blocks.OAK_LOG)
                                    .lightLevel(state -> 7)));
    public static final RegistryObject<Block> GREATWOOD_PLANKS =
            registerWithItem("blockwooden_device_greatwood_planks",
                    () -> new Block(Block.Properties.copy(Blocks.OAK_PLANKS)));
    public static final RegistryObject<Block> SILVERWOOD_PLANKS =
            registerWithItem("blockwooden_device_silverwood_planks",
                    () -> new Block(Block.Properties.copy(Blocks.OAK_PLANKS)));
    public static final RegistryObject<LeavesBlock> GREATWOOD_LEAVES =
            registerWithItem("blockmagical_leaves_greatwood",
                    () -> new LeavesBlock(
                            Block.Properties.copy(Blocks.OAK_LEAVES)));
    public static final RegistryObject<LeavesBlock> SILVERWOOD_LEAVES =
            registerWithItem("blockmagical_leaves_silverwood",
                    () -> new LeavesBlock(
                            Block.Properties.copy(Blocks.OAK_LEAVES)
                                    .lightLevel(state -> 7)));
    public static final RegistryObject<SaplingBlock> GREATWOOD_SAPLING =
            registerWithItem("blockcustomplant_greatwood_sapling",
                    () -> new SaplingBlock(
                            new MagicalTreeGrower(MagicalTreeGrower.GREATWOOD),
                            Block.Properties.copy(Blocks.OAK_SAPLING)));
    public static final RegistryObject<SaplingBlock> SILVERWOOD_SAPLING =
            registerWithItem("blockcustomplant_silverwood_sapling",
                    () -> new SaplingBlock(
                            new MagicalTreeGrower(MagicalTreeGrower.SILVERWOOD),
                            Block.Properties.copy(Blocks.OAK_SAPLING)
                                    .lightLevel(state -> 8)));
    public static final RegistryObject<MagicalPlantBlock> SHIMMERLEAF =
            registerWithItem("blockcustomplant_shimmerleaf",
                    () -> new MagicalPlantBlock(
                            MagicalPlantBlock.Kind.SHIMMERLEAF,
                            Block.Properties.copy(Blocks.DANDELION)
                                    .lightLevel(state -> 8)));
    public static final RegistryObject<MagicalPlantBlock> CINDERPEARL =
            registerWithItem("blockcustomplant_cinderpearl",
                    () -> new MagicalPlantBlock(
                            MagicalPlantBlock.Kind.CINDERPEARL,
                            Block.Properties.copy(Blocks.DEAD_BUSH)
                                    .lightLevel(state -> 8)));
    public static final RegistryObject<Block> ELDRITCH_STONE =
            registerWithItem("blockeldritch_deco",
                    () -> new Block(Block.Properties.copy(Blocks.DEEPSLATE_TILES)
                            .strength(15.0F, 1200.0F)
                            .lightLevel(state -> 5)));
    public static final RegistryObject<Block> ELDRITCH_GLYPH =
            registerWithItem("blockeldritch_glyphed",
                    () -> new Block(Block.Properties.copy(Blocks.DEEPSLATE_TILES)
                            .strength(2.0F, 30.0F)
                            .lightLevel(state -> 12)));
    public static final RegistryObject<BlockEldritchPortal> ELDRITCH_PORTAL =
            registerWithItem("blockportaleldritch",
                    () -> new BlockEldritchPortal(Block.Properties.of()
                            .noCollission()
                            .noOcclusion()
                            .lightLevel(state -> 15)
                            .strength(-1.0F, 3600000.0F)));

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private static RegistryObject<InfusedOreBlock> infusedOre(
            String name,
            Aspect aspect) {
        RegistryObject<InfusedOreBlock> block = BLOCKS.register(
                name, () -> new InfusedOreBlock(aspect.getColor()));
        ModItems.ITEMS.register(
                name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    private static <T extends Block> RegistryObject<T> registerWithItem(
            String name,
            java.util.function.Supplier<T> supplier) {
        RegistryObject<T> block = BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(
                name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
