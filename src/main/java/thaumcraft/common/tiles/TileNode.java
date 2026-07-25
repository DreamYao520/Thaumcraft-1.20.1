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

public final class TileNode extends BlockEntity {
    private static final int MAX_VIS = 5000;
    private final int[] vis = new int[6];
    private boolean initialized;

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

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, TileNode node) {
        if (level.getGameTime() % 200 != 0) {
            return;
        }
        boolean changed = false;
        for (int index = 0; index < node.vis.length; index++) {
            if (node.vis[index] < MAX_VIS) {
                node.vis[index]++;
                changed = true;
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
        for (int index = 0; index < vis.length; index++) {
            tag.putInt(Aspect.getPrimalAspects().get(index).getTag(), vis[index]);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        initialized = tag.getBoolean("initialized");
        for (int index = 0; index < vis.length; index++) {
            vis[index] = Math.max(0, Math.min(
                    MAX_VIS,
                    tag.getInt(Aspect.getPrimalAspects().get(index).getTag())));
        }
    }
}
