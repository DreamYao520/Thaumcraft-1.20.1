package thaumcraft.common.lib.essentia;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.registry.ModBlocks;

/** Bounded server-side routing for the one-unit TC4 essentia transport cadence. */
public final class EssentiaNetwork {
    private static final int MAX_NODES = 128;

    private EssentiaNetwork() {
    }

    public static boolean route(Level level, BlockPos source, Aspect aspect) {
        if (level == null || level.isClientSide || aspect == null) return false;
        Queue<BlockPos> open = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        for (Direction direction : Direction.values()) {
            BlockPos next = source.relative(direction);
            if (isConduit(level, next)) open.add(next);
            else if (accept(level, next, aspect)) return true;
        }
        while (!open.isEmpty() && visited.size() < MAX_NODES) {
            BlockPos current = open.remove();
            if (!visited.add(current)) continue;
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (next.equals(source) || visited.contains(next)) continue;
                if (accept(level, next, aspect)) return true;
                if (isConduit(level, next)) open.add(next);
            }
        }
        return false;
    }

    private static boolean accept(Level level, BlockPos pos, Aspect aspect) {
        return level.getBlockEntity(pos) instanceof EssentiaStorage storage
                && storage.insertEssentia(aspect, 1);
    }

    private static boolean isConduit(Level level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (state.is(ModBlocks.ESSENTIA_TUBE.get())) return true;
        if (state.is(ModBlocks.ESSENTIA_VALVE.get())) {
            return !state.getValue(
                    thaumcraft.common.blocks.BlockEssentiaValve.POWERED);
        }
        return state.is(ModBlocks.ESSENTIA_BUFFER.get());
    }
}
