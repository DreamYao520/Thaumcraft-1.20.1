package thaumcraft.common.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.registry.ModBlocks;

@Mod.EventBusSubscriber(
        modid = Thaumcraft.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class OuterLandsChunkEvents {
    private static final int FLOOR_Y = 48;

    private OuterLandsChunkEvents() {
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !level.dimension().equals(ModDimensions.OUTER_LANDS)) {
            return;
        }
        ChunkPos chunkPos = event.getChunk().getPos();
        BlockPos marker = new BlockPos(
                chunkPos.getMinBlockX() + 1,
                FLOOR_Y,
                chunkPos.getMinBlockZ() + 1);
        BlockState markerState = event.getChunk().getBlockState(marker);
        if (markerState.is(ModBlocks.ELDRITCH_STONE.get())
                || markerState.is(ModBlocks.ELDRITCH_GLYPH.get())) {
            return;
        }
        OuterLandsMazeFeature.generate(event.getChunk());
    }
}
