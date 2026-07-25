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

    private ModBlockEntities() {
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
