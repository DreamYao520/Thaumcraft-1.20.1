package thaumcraft.common.registry;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.tiles.TileNode;
import thaumcraft.common.tiles.TileArcaneWorkbench;
import thaumcraft.common.tiles.TileCrucible;
import thaumcraft.common.tiles.TilePedestal;
import thaumcraft.common.tiles.TileInfusionMatrix;
import thaumcraft.common.tiles.TileEssentiaJar;
import thaumcraft.common.tiles.TileAlchemyFurnace;
import thaumcraft.common.tiles.TileAlembic;
import thaumcraft.common.tiles.TileEssentiaBuffer;
import thaumcraft.common.tiles.TilePortableHole;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(
                    ForgeRegistries.BLOCK_ENTITY_TYPES, Thaumcraft.MODID);

    public static final RegistryObject<BlockEntityType<TileNode>> NODE =
            BLOCK_ENTITIES.register(
                    "tilenode",
                    () -> BlockEntityType.Builder.of(
                            TileNode::new, ModBlocks.AIRY_NODE.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<TileArcaneWorkbench>>
            ARCANE_WORKBENCH = BLOCK_ENTITIES.register(
                    "tilearcaneworkbench",
                    () -> BlockEntityType.Builder.of(
                            TileArcaneWorkbench::new,
                            ModBlocks.ARCANE_WORKBENCH.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<TileCrucible>> CRUCIBLE =
            BLOCK_ENTITIES.register(
                    "tilecrucible",
                    () -> BlockEntityType.Builder.of(
                            TileCrucible::new, ModBlocks.CRUCIBLE.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<TilePedestal>> PEDESTAL =
            BLOCK_ENTITIES.register("tilepedestal",
                    () -> BlockEntityType.Builder.of(
                            TilePedestal::new, ModBlocks.ARCANE_PEDESTAL.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<TileInfusionMatrix>>
            INFUSION_MATRIX = BLOCK_ENTITIES.register("tileinfusionmatrix",
                    () -> BlockEntityType.Builder.of(
                            TileInfusionMatrix::new, ModBlocks.INFUSION_MATRIX.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<TileEssentiaJar>>
            ESSENTIA_JAR = BLOCK_ENTITIES.register("tilejarfillable",
                    () -> BlockEntityType.Builder.of(
                            TileEssentiaJar::new, ModBlocks.ESSENTIA_JAR.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<TileAlchemyFurnace>>
            ALCHEMY_FURNACE = BLOCK_ENTITIES.register("tilealchemyfurnace",
                    () -> BlockEntityType.Builder.of(
                            TileAlchemyFurnace::new, ModBlocks.ALCHEMY_FURNACE.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<TileAlembic>> ALEMBIC =
            BLOCK_ENTITIES.register("tilealembic",
                    () -> BlockEntityType.Builder.of(
                            TileAlembic::new, ModBlocks.ALEMBIC.get()).build(null));
    public static final RegistryObject<BlockEntityType<TileEssentiaBuffer>>
            ESSENTIA_BUFFER = BLOCK_ENTITIES.register("tiletubebuffer",
                    () -> BlockEntityType.Builder.of(
                            TileEssentiaBuffer::new, ModBlocks.ESSENTIA_BUFFER.get())
                            .build(null));
    public static final RegistryObject<BlockEntityType<TilePortableHole>>
            PORTABLE_HOLE = BLOCK_ENTITIES.register("tilehole",
                    () -> BlockEntityType.Builder.of(
                            TilePortableHole::new,
                            ModBlocks.PORTABLE_HOLE.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
