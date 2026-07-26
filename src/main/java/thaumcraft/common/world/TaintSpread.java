package thaumcraft.common.world;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import thaumcraft.common.config.ThaumcraftConfig;
import thaumcraft.common.registry.ModBlocks;

public final class TaintSpread {
    private TaintSpread() {
    }

    public static boolean isTainted(ServerLevel level, BlockPos pos) {
        return level.getBiome(pos).is(ModBiomes.TAINT);
    }

    public static int adjacentTaint(ServerLevel level, BlockPos pos) {
        int count = 0;
        for (Direction direction : Direction.values()) {
            BlockState state = level.getBlockState(pos.relative(direction));
            if (isTaintBlock(state)) {
                count++;
            }
        }
        return count;
    }

    public static boolean hasNonTaintSolidSupport(
            ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos support = pos.relative(direction);
            BlockState state = level.getBlockState(support);
            if (!isTaintBlock(state) && state.isFaceSturdy(
                    level, support, direction.getOpposite())) {
                return true;
            }
        }
        return false;
    }

    public static boolean taintBiomeSpread(
            ServerLevel level, BlockPos origin,
            net.minecraft.util.RandomSource random) {
        int rate = ThaumcraftConfig.TAINT_SPREAD_RATE.get();
        if (rate <= 0) {
            return false;
        }
        BlockPos target = origin.offset(
                random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
        if (!level.hasChunkAt(target)
                || isTainted(level, target)
                || random.nextInt(rate * 5) != 0
                || adjacentTaint(level, origin) < 2) {
            return false;
        }
        return setBiome(level, target, ModBiomes.TAINT);
    }

    public static boolean spreadFibresOrMaterial(
            ServerLevel level, BlockPos origin,
            net.minecraft.util.RandomSource random) {
        BlockPos target = origin.offset(
                random.nextInt(3) - 1,
                random.nextInt(5) - 3,
                random.nextInt(3) - 1);
        if (!level.hasChunkAt(target) || !isTainted(level, target)) {
            return false;
        }
        BlockState state = level.getBlockState(target);
        boolean replaceable = state.canBeReplaced()
                || state.is(BlockTags.FLOWERS)
                || state.is(BlockTags.LEAVES);
        if (replaceable && state.getFluidState().isEmpty()
                && hasNonTaintSolidSupport(level, target)) {
            level.setBlock(
                    target, ModBlocks.TAINT_FIBRES.get().defaultBlockState(), 3);
            return true;
        }
        return corruptBlock(level, target);
    }

    public static boolean corruptBlock(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        int neighbors = adjacentTaint(level, pos);
        if (neighbors >= 2
                && (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES))) {
            return level.setBlock(
                    pos, ModBlocks.TAINT_FIBROUS.get().defaultBlockState(), 3);
        }
        if (neighbors >= 3 && (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.MUD)
                || state.is(Blocks.SAND)
                || state.is(Blocks.RED_SAND)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.CLAY)
                || state.is(BlockTags.BASE_STONE_OVERWORLD))) {
            return level.setBlock(
                    pos, ModBlocks.TAINT_SOIL.get().defaultBlockState(), 3);
        }
        return false;
    }

    public static boolean setBiome(
            ServerLevel level, BlockPos pos,
            net.minecraft.resources.ResourceKey<Biome> biomeKey) {
        if (!level.hasChunkAt(pos)) {
            return false;
        }
        Holder<Biome> target = level.registryAccess()
                .registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(biomeKey);
        LevelChunk chunk = level.getChunkSource().getChunkNow(
                pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) {
            return false;
        }
        int quartX = (pos.getX() & 15) >> 2;
        int quartZ = (pos.getZ() & 15) >> 2;
        boolean changed = false;
        for (LevelChunkSection section : chunk.getSections()) {
            @SuppressWarnings("unchecked")
            PalettedContainer<Holder<Biome>> biomes =
                    (PalettedContainer<Holder<Biome>>) section.getBiomes();
            for (int quartY = 0; quartY < 4; quartY++) {
                if (!biomes.get(quartX, quartY, quartZ).is(biomeKey)) {
                    biomes.set(quartX, quartY, quartZ, target);
                    changed = true;
                }
            }
        }
        if (changed) {
            chunk.setUnsaved(true);
            level.getChunkSource().chunkMap.resendBiomesForChunks(
                    List.of(chunk));
        }
        return changed;
    }

    public static boolean isTaintBlock(BlockState state) {
        return state.is(ModBlocks.TAINT_FIBROUS.get())
                || state.is(ModBlocks.TAINT_SOIL.get())
                || state.is(ModBlocks.TAINT_CRUSTED.get())
                || state.is(ModBlocks.TAINT_FIBRES.get());
    }
}
