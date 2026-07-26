package thaumcraft.common.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.items.wands.ItemWandCasting;
import thaumcraft.common.registry.ModBlockEntities;
import thaumcraft.common.lib.research.ResearchService;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import thaumcraft.api.nodes.NodeType;
import thaumcraft.common.world.ModBiomes;
import thaumcraft.common.world.TaintSpread;

public final class TileNode extends BlockEntity {
    private static final int MAX_VIS = 5000;
    private final int[] vis = new int[6];
    private boolean initialized;
    private NodeType nodeType = NodeType.NORMAL;

    public TileNode(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NODE.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!initialized && level != null && !level.isClientSide) {
            for (int index = 0; index < vis.length; index++) {
                vis[index] = 2500 + level.random.nextInt(2501);
            }
            nodeType = createRandomType((ServerLevel) level, worldPosition);
            initialized = true;
            setChanged();
        }
    }

    public void transferVisTo(ItemStack wand, Player player) {
        if (!ItemWandCasting.isWand(wand) || level == null) {
            return;
        }
        int moved = 0;
        var primals = Aspect.getPrimalAspects();
        for (int index = 0; index < primals.size(); index++) {
            int offered = Math.min(100, vis[index]);
            int leftover = ItemWandCasting.addVis(
                    wand, primals.get(index), offered, true);
            int accepted = offered - leftover;
            vis[index] -= accepted;
            moved += accepted;
        }
        if (moved > 0) {
            setChanged();
            level.playSound(
                    null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.BLOCKS, 0.5F, 1.4F);
            if (player != null) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable(
                                "message.thaumcraft.node.drained",
                                String.format(java.util.Locale.ROOT, "%.2f", moved / 100.0D)),
                        true);
                if (player instanceof ServerPlayer serverPlayer) {
                    ResearchService.complete(serverPlayer, "WAND");
                    ResearchService.complete(serverPlayer, "AURA_NODES");
                    PlayerKnowledgeApi.sync(serverPlayer);
                }
            }
        }
    }

    public int drainVis(Aspect aspect, int requested) {
        int index = Aspect.getPrimalAspects().indexOf(aspect);
        if (index < 0 || requested <= 0) return 0;
        int drained = Math.min(requested, vis[index]);
        if (drained > 0) {
            vis[index] -= drained;
            setChanged();
        }
        return drained;
    }

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, TileNode node) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean changed = node.handleNodeBiome(serverLevel);
        if (level.getGameTime() % 200 == 0) {
            for (int index = 0; index < node.vis.length; index++) {
                if (node.vis[index] < MAX_VIS) {
                    node.vis[index]++;
                    changed = true;
                }
            }
        }
        if (changed) {
            node.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("initialized", initialized);
        tag.putByte("type", (byte) nodeType.ordinal());
        for (int index = 0; index < vis.length; index++) {
            tag.putInt(Aspect.getPrimalAspects().get(index).getTag(), vis[index]);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        initialized = tag.getBoolean("initialized");
        int type = tag.getByte("type");
        nodeType = type >= 0 && type < NodeType.values().length
                ? NodeType.values()[type] : NodeType.NORMAL;
        for (int index = 0; index < vis.length; index++) {
            vis[index] = Math.max(0, Math.min(
                    MAX_VIS,
                    tag.getInt(Aspect.getPrimalAspects().get(index).getTag())));
        }
    }

    public NodeType getNodeType() {
        return nodeType;
    }

    private static NodeType createRandomType(
            ServerLevel level, BlockPos position) {
        NodeType type = NodeType.NORMAL;
        if (level.random.nextInt(18) == 0) {
            type = switch (level.random.nextInt(10)) {
                case 0, 1, 2 -> NodeType.DARK;
                case 3, 4, 5 -> NodeType.UNSTABLE;
                case 6, 7, 8 -> NodeType.PURE;
                default -> NodeType.HUNGRY;
            };
        }
        if (type != NodeType.PURE
                && level.getBiome(position).is(ModBiomes.TAINT)
                && level.random.nextBoolean()) {
            type = NodeType.TAINTED;
        }
        return type;
    }

    private boolean handleNodeBiome(ServerLevel level) {
        long time = level.getGameTime();
        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }
        if (nodeType == NodeType.TAINTED && time % 50 == 0) {
            int x = worldPosition.getX()
                    + level.random.nextInt(8) - level.random.nextInt(8);
            int z = worldPosition.getZ()
                    + level.random.nextInt(8) - level.random.nextInt(8);
            BlockPos target = new BlockPos(x, worldPosition.getY(), z);
            boolean changed = TaintSpread.setBiome(
                    level, target, ModBiomes.TAINT);
            if (level.random.nextBoolean()) {
                BlockPos fibre = worldPosition.offset(
                        level.random.nextInt(5) - level.random.nextInt(5),
                        level.random.nextInt(5) - level.random.nextInt(5),
                        level.random.nextInt(5) - level.random.nextInt(5));
                if (level.getBlockState(fibre).canBeReplaced()
                        && TaintSpread.hasNonTaintSolidSupport(level, fibre)) {
                    level.setBlock(fibre,
                            thaumcraft.common.registry.ModBlocks.TAINT_FIBRES
                                    .get().defaultBlockState(),
                            3);
                    changed = true;
                }
            }
            return changed;
        }
        if (nodeType != NodeType.PURE
                && nodeType != NodeType.TAINTED
                && time % 100 == 0
                && level.getBiome(worldPosition).is(ModBiomes.TAINT)
                && level.random.nextInt(500) == 0) {
            nodeType = NodeType.TAINTED;
            return true;
        }
        if (nodeType == NodeType.DARK && time % 50 == 0) {
            BlockPos target = worldPosition.offset(
                    level.random.nextInt(12) - level.random.nextInt(12),
                    0,
                    level.random.nextInt(12) - level.random.nextInt(12));
            return TaintSpread.setBiome(level, target, ModBiomes.EERIE);
        }
        if (nodeType == NodeType.PURE && time % 50 == 0) {
            BlockPos target = worldPosition.offset(
                    level.random.nextInt(8) - level.random.nextInt(8),
                    0,
                    level.random.nextInt(8) - level.random.nextInt(8));
            if (level.getBiome(target).is(ModBiomes.TAINT)) {
                return TaintSpread.setBiome(
                        level, target, ModBiomes.MAGICAL_FOREST);
            }
        }
        return false;
    }
}
