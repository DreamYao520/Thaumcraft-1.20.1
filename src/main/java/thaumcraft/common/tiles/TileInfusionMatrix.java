package thaumcraft.common.tiles;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import thaumcraft.api.aspects.*;
import thaumcraft.api.crafting.InfusionRecipeDefinition;
import thaumcraft.common.blocks.BlockInfusionMatrix;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import thaumcraft.common.lib.crafting.InfusionRecipeRegistry;
import thaumcraft.common.registry.*;

public final class TileInfusionMatrix extends BlockEntity {
    private static final int RANGE = 8;
    private boolean crafting;
    private ResourceLocation recipeId;
    private AspectList remaining = new AspectList();
    private final List<BlockPos> componentPedestals = new ArrayList<>();
    private int componentIndex;
    private int instability;
    private int progress;
    private UUID owner;

    public TileInfusionMatrix(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INFUSION_MATRIX.get(), pos, state);
    }

    public boolean isCrafting() { return crafting; }
    public int getProgress() { return progress; }

    public void onWandUse(Player player) {
        if (level == null || level.isClientSide) return;
        boolean active = getBlockState().getValue(BlockInfusionMatrix.ACTIVE);
        if (!active) {
            if (!validStructure()) {
                player.displayClientMessage(Component.translatable(
                        "message.thaumcraft.infusion.invalid_structure"), true);
                return;
            }
            level.setBlock(worldPosition, getBlockState().setValue(
                    BlockInfusionMatrix.ACTIVE, true), 3);
            level.playSound(null, worldPosition, ModSounds.INFUSER_START.get(),
                    SoundSource.BLOCKS, 0.8F, 1.0F);
            player.displayClientMessage(Component.translatable(
                    "message.thaumcraft.infusion.activated"), true);
            return;
        }
        if (crafting) {
            player.displayClientMessage(Component.translatable(
                    "message.thaumcraft.infusion.busy", progress), true);
            return;
        }
        startCraft(player);
    }

    private void startCraft(Player player) {
        if (!validStructure()) {
            deactivate();
            player.displayClientMessage(Component.translatable(
                    "message.thaumcraft.infusion.invalid_structure"), true);
            return;
        }
        TilePedestal center = centerPedestal();
        if (center == null || center.isEmpty()) {
            player.displayClientMessage(Component.translatable(
                    "message.thaumcraft.infusion.no_central"), true);
            return;
        }
        List<TilePedestal> pedestals = componentTiles();
        List<ItemStack> supplied = pedestals.stream()
                .map(tile -> tile.getItem(0)).toList();
        Optional<InfusionRecipeDefinition> match =
                InfusionRecipeRegistry.find(center.getItem(0), supplied);
        if (match.isEmpty()) {
            player.displayClientMessage(Component.translatable(
                    "message.thaumcraft.infusion.no_recipe"), true);
            return;
        }
        InfusionRecipeDefinition recipe = match.get();
        boolean[] unlocked = {recipe.research().isBlank()};
        PlayerKnowledgeApi.get(player).ifPresent(knowledge ->
                unlocked[0] = recipe.research().isBlank()
                        || knowledge.isResearchComplete(recipe.research()));
        if (!unlocked[0]) {
            player.displayClientMessage(Component.translatable(
                    "message.thaumcraft.infusion.missing_research",
                    recipe.research()), true);
            return;
        }
        recipeId = recipe.id();
        remaining = recipe.aspects().copy();
        componentPedestals.clear();
        pedestals.forEach(tile -> componentPedestals.add(tile.getBlockPos()));
        componentIndex = 0;
        progress = 0;
        instability = recipe.instability() + calculateAsymmetry(pedestals);
        owner = player.getUUID();
        crafting = true;
        sync();
        level.playSound(null, worldPosition, ModSounds.CRAFT_START.get(),
                SoundSource.BLOCKS, 0.9F, 1.0F);
        player.displayClientMessage(Component.translatable(
                "message.thaumcraft.infusion.started", instability), true);
    }

    public static void serverTick(Level level, BlockPos pos,
            BlockState state, TileInfusionMatrix matrix) {
        if (!matrix.crafting || level.getGameTime() % 10 != 0) return;
        matrix.tickCraft();
    }

    private void tickCraft() {
        if (!(level instanceof ServerLevel server)) return;
        if (!validStructure()) {
            abort(true);
            return;
        }
        InfusionRecipeDefinition recipe = recipeId == null ? null
                : InfusionRecipeRegistry.get(recipeId);
        if (recipe == null) return;
        TilePedestal center = centerPedestal();
        if (center == null || !recipe.centralInput().test(center.getItem(0))) {
            abort(true);
            return;
        }
        if (server.random.nextInt(500) <= instability) triggerInstability(server);
        Aspect next = firstRemainingAspect();
        if (next != null) {
            if (drainNearbyJar(next)) {
                remaining.remove(next, 1);
                progress++;
                beamParticles(server, next.getColor());
                level.playSound(null, worldPosition, ModSounds.INFUSER.get(),
                        SoundSource.BLOCKS, 0.35F, 0.9F + server.random.nextFloat() * 0.2F);
                sync();
            }
            return;
        }
        if (componentIndex < componentPedestals.size()) {
            BlockPos pedestalPos = componentPedestals.get(componentIndex);
            if (!(level.getBlockEntity(pedestalPos) instanceof TilePedestal pedestal)
                    || pedestal.isEmpty()) {
                abort(true);
                return;
            }
            pedestal.removeItem(0, 1);
            componentIndex++;
            progress++;
            beamParticles(server, 0xA000FF);
            sync();
            return;
        }
        center.setItem(0, recipe.result());
        crafting = false;
        level.playSound(null, worldPosition, ModSounds.CRAFT_START.get(),
                SoundSource.BLOCKS, 1.0F, 1.45F);
        server.sendParticles(DustParticleOptions.REDSTONE,
                worldPosition.getX() + 0.5D, worldPosition.getY() - 1.0D,
                worldPosition.getZ() + 0.5D, 40, 0.6D, 0.6D, 0.6D, 0.02D);
        clearCraftState();
        sync();
    }

    private Aspect firstRemainingAspect() {
        Aspect[] aspects = remaining.getAspectsSorted();
        return aspects.length == 0 ? null : aspects[0];
    }

    private boolean drainNearbyJar(Aspect aspect) {
        for (BlockPos pos : BlockPos.betweenClosed(
                worldPosition.offset(-12, -6, -12),
                worldPosition.offset(12, 6, 12))) {
            if (level.getBlockEntity(pos) instanceof TileEssentiaJar jar
                    && jar.drain(aspect, 1)) return true;
        }
        return false;
    }

    private void triggerInstability(ServerLevel server) {
        int event = server.random.nextInt(4);
        if (event == 0) {
            List<TilePedestal> occupied = componentTiles();
            if (!occupied.isEmpty()) {
                TilePedestal pedestal = occupied.get(server.random.nextInt(occupied.size()));
                ItemStack ejected = pedestal.removeItemNoUpdate(0);
                ItemEntity entity = new ItemEntity(level,
                        pedestal.getBlockPos().getX() + 0.5D,
                        pedestal.getBlockPos().getY() + 1.2D,
                        pedestal.getBlockPos().getZ() + 0.5D, ejected);
                entity.setDeltaMovement(
                        (server.random.nextDouble() - 0.5D) * 0.4D, 0.35D,
                        (server.random.nextDouble() - 0.5D) * 0.4D);
                level.addFreshEntity(entity);
            }
        } else if (event == 1) {
            BlockPos target = worldPosition.below().offset(
                    server.random.nextInt(5) - 2, 0,
                    server.random.nextInt(5) - 2);
            if (level.isEmptyBlock(target)) {
                level.setBlock(target, (server.random.nextBoolean()
                        ? ModBlocks.FLUX_GOO.get() : ModBlocks.FLUX_GAS.get())
                        .defaultBlockState(), 3);
            }
        } else if (event == 2) {
            for (Player player : level.getEntitiesOfClass(
                    Player.class, new net.minecraft.world.phys.AABB(
                            worldPosition).inflate(6))) {
                player.hurt(level.damageSources().magic(), 2.0F);
            }
        } else {
            server.explode(null,
                    worldPosition.getX() + 0.5D, worldPosition.getY() - 1,
                    worldPosition.getZ() + 0.5D, 1.0F,
                    Level.ExplosionInteraction.NONE);
        }
        level.playSound(null, worldPosition, ModSounds.CRAFT_FAIL.get(),
                SoundSource.BLOCKS, 0.65F, 0.8F);
    }

    private void beamParticles(ServerLevel server, int color) {
        float r = ((color >> 16) & 255) / 255.0F;
        float g = ((color >> 8) & 255) / 255.0F;
        float b = (color & 255) / 255.0F;
        server.sendParticles(new DustParticleOptions(new Vector3f(r, g, b), 1.0F),
                worldPosition.getX() + 0.5D, worldPosition.getY() - 0.5D,
                worldPosition.getZ() + 0.5D, 12, 0.5D, 0.5D, 0.5D, 0.01D);
    }

    public void abort(boolean dangerous) {
        if (!crafting || level == null) return;
        crafting = false;
        if (dangerous && !level.isClientSide) {
            level.playSound(null, worldPosition, ModSounds.CRAFT_FAIL.get(),
                    SoundSource.BLOCKS, 1.0F, 0.7F);
            level.explode(null,
                    worldPosition.getX() + 0.5D, worldPosition.getY() - 1,
                    worldPosition.getZ() + 0.5D, 1.5F,
                    Level.ExplosionInteraction.NONE);
        }
        clearCraftState();
        sync();
    }

    private void clearCraftState() {
        recipeId = null;
        remaining = new AspectList();
        componentPedestals.clear();
        componentIndex = 0;
        instability = 0;
        progress = 0;
        owner = null;
    }

    private void deactivate() {
        if (level != null && getBlockState().hasProperty(BlockInfusionMatrix.ACTIVE)) {
            level.setBlock(worldPosition, getBlockState().setValue(
                    BlockInfusionMatrix.ACTIVE, false), 3);
        }
    }

    private boolean validStructure() {
        if (centerPedestal() == null) return false;
        for (int x : new int[] {-1, 1}) {
            for (int z : new int[] {-1, 1}) {
                if (!level.getBlockState(worldPosition.offset(x, -2, z))
                        .is(ModBlocks.INFUSION_PILLAR.get())) return false;
            }
        }
        return true;
    }

    private TilePedestal centerPedestal() {
        if (level == null) return null;
        return level.getBlockEntity(worldPosition.below(2)) instanceof TilePedestal tile
                ? tile : null;
    }

    private List<TilePedestal> componentTiles() {
        if (level == null) return List.of();
        BlockPos center = worldPosition.below(2);
        List<TilePedestal> result = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(
                worldPosition.offset(-RANGE, -3, -RANGE),
                worldPosition.offset(RANGE, 1, RANGE))) {
            if (!pos.equals(center)
                    && level.getBlockEntity(pos) instanceof TilePedestal pedestal
                    && !pedestal.isEmpty()) result.add(pedestal);
        }
        result.sort(Comparator.comparingDouble(tile ->
                tile.getBlockPos().distSqr(worldPosition)));
        return result;
    }

    private int calculateAsymmetry(List<TilePedestal> pedestals) {
        Map<BlockPos, ItemStack> placed = new HashMap<>();
        for (TilePedestal tile : pedestals) {
            placed.put(tile.getBlockPos().subtract(worldPosition), tile.getItem(0));
        }
        int mismatches = 0;
        for (Map.Entry<BlockPos, ItemStack> entry : placed.entrySet()) {
            BlockPos opposite = new BlockPos(
                    -entry.getKey().getX(), entry.getKey().getY(),
                    -entry.getKey().getZ());
            ItemStack mirror = placed.get(opposite);
            if (mirror == null || !ItemStack.isSameItemSameTags(entry.getValue(), mirror)) {
                mismatches++;
            }
        }
        return mismatches;
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(
                worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Crafting", crafting);
        if (recipeId != null) tag.putString("Recipe", recipeId.toString());
        remaining.writeToNBT(tag, "RemainingAspects");
        LongArrayTag positions = new LongArrayTag(
                componentPedestals.stream().mapToLong(BlockPos::asLong).toArray());
        tag.put("Pedestals", positions);
        tag.putInt("ComponentIndex", componentIndex);
        tag.putInt("Instability", instability);
        tag.putInt("Progress", progress);
        if (owner != null) tag.putUUID("Owner", owner);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        crafting = tag.getBoolean("Crafting");
        recipeId = ResourceLocation.tryParse(tag.getString("Recipe"));
        remaining = new AspectList();
        remaining.readFromNBT(tag, "RemainingAspects");
        componentPedestals.clear();
        for (long value : tag.getLongArray("Pedestals")) {
            componentPedestals.add(BlockPos.of(value));
        }
        componentIndex = Math.max(0, tag.getInt("ComponentIndex"));
        instability = Math.max(0, tag.getInt("Instability"));
        progress = Math.max(0, tag.getInt("Progress"));
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override public void onDataPacket(Connection connection,
            ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) load(packet.getTag());
    }
}
