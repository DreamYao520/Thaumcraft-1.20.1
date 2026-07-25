package thaumcraft.common.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import thaumcraft.api.aspects.*;
import thaumcraft.api.crafting.CrucibleRecipeDefinition;
import thaumcraft.common.blocks.BlockCrucible;
import thaumcraft.common.blocks.AbstractFluxBlock;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import thaumcraft.common.lib.crafting.*;
import thaumcraft.common.lib.research.*;
import thaumcraft.common.registry.ModBlockEntities;
import thaumcraft.common.items.ItemEssence;

public final class TileCrucible extends BlockEntity {
    public static final int CAPACITY = 1000;
    public static final int MAX_ASPECTS = 100;
    private short heat;
    private int water;
    private AspectList aspects = new AspectList();

    public TileCrucible(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRUCIBLE.get(), pos, state);
    }

    public boolean fillWater() {
        if (level == null || level.isClientSide || water >= CAPACITY) return false;
        water = CAPACITY;
        syncLevel();
        return true;
    }

    public boolean drainWater() {
        if (level == null || level.isClientSide || water < CAPACITY || aspects.size() > 0) return false;
        water = 0;
        syncLevel();
        return true;
    }

    public void empty() {
        int remnants = aspects.visSize() / 2;
        for (int index = 0; index < remnants; index++) {
            if (level != null && level.random.nextInt(4) == 0) {
                placeFluxPollution();
            }
        }
        water = 0;
        aspects = new AspectList();
        heat = 0;
        syncLevel();
    }

    public boolean processOne(ItemStack stack, ServerPlayer player) {
        if (!canProcess() || stack.isEmpty()) return false;
        var recipe = CrucibleRecipeRegistry.find(stack, aspects);
        if (recipe.isPresent()) {
            craft(recipe.get(), stack, player);
            return true;
        }
        AspectList dissolved = ItemAspectRegistry.get(stack);
        if (dissolved.size() == 0) return false;
        aspects.add(dissolved);
        stack.shrink(1);
        setChanged();
        level.playSound(null, worldPosition, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE,
                SoundSource.BLOCKS, 0.35F, 1.2F);
        return true;
    }

    /**
     * Transitional 1.20.1 essentia collection path until alembic transport is
     * migrated: an empty phial draws eight units from a heated crucible.
     */
    public ItemStack extractEssentiaPhial() {
        if (!canProcess()) return ItemStack.EMPTY;
        for (Aspect aspect : aspects.getAspectsSortedAmount()) {
            if (aspects.getAmount(aspect) >= ItemEssence.PHIAL_AMOUNT) {
                aspects.remove(aspect, ItemEssence.PHIAL_AMOUNT);
                syncLevel();
                return ItemEssence.create(aspect, ItemEssence.PHIAL_AMOUNT);
            }
        }
        return ItemStack.EMPTY;
    }

    private void craft(CrucibleRecipeDefinition recipe, ItemStack catalyst,
            ServerPlayer player) {
        catalyst.shrink(1);
        for (Aspect aspect : recipe.aspects().getAspects()) {
            aspects.remove(aspect, recipe.aspects().getAmount(aspect));
        }
        water = Math.max(0, water - 50);
        ItemEntity output = new ItemEntity(level,
                worldPosition.getX() + 0.5D,
                worldPosition.getY() + 1.05D,
                worldPosition.getZ() + 0.5D,
                recipe.result().copy());
        output.setDeltaMovement(0, 0.18D, 0);
        level.addFreshEntity(output);
        level.playSound(null, worldPosition, SoundEvents.GENERIC_SPLASH,
                SoundSource.BLOCKS, 0.6F, 1.4F);
        if (player != null) {
            ResearchService.complete(player, "CRUCIBLE");
            if (!recipe.research().isEmpty()) {
                ResearchService.complete(player, recipe.research());
            }
            PlayerKnowledgeApi.sync(player);
        }
        syncLevel();
    }

    public static void serverTick(Level level, BlockPos pos,
            BlockState state, TileCrucible crucible) {
        boolean heated = isHeatSource(level.getBlockState(pos.below()));
        if (crucible.water > 0 && heated) {
            if (crucible.heat < 200) crucible.heat++;
        } else if (crucible.heat > 0) {
            crucible.heat--;
        }
        if (crucible.canProcess() && level.getGameTime() % 5 == 0) {
            for (ItemEntity entity : level.getEntitiesOfClass(
                    ItemEntity.class,
                    new AABB(pos).move(0, 0.5D, 0).inflate(0.05D))) {
                if (crucible.processOne(entity.getItem(), null)
                        && entity.getItem().isEmpty()) entity.discard();
            }
        }
        if (crucible.aspects.visSize() > MAX_ASPECTS
                && level.getGameTime() % 20 == 0) {
            crucible.spillPollution();
        }
        if (level.getGameTime() % 20 == 0) crucible.setChanged();
    }

    private static boolean isHeatSource(BlockState state) {
        return state.is(net.minecraft.world.level.block.Blocks.FIRE)
                || state.is(net.minecraft.world.level.block.Blocks.SOUL_FIRE)
                || state.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)
                || state.getBlock() instanceof CampfireBlock
                    && state.getValue(CampfireBlock.LIT)
                || state.is(thaumcraft.common.registry.ModBlocks.NITOR.get());
    }

    private boolean canProcess() {
        return level != null && !level.isClientSide && water > 0 && heat > 150;
    }

    private void spillPollution() {
        Aspect[] present = aspects.getAspects();
        if (present.length == 0) return;
        aspects.remove(present[level.random.nextInt(present.length)], 1);
        if (level.random.nextInt(4) == 0) placeFluxPollution();
        setChanged();
    }

    private void placeFluxPollution() {
        BlockPos target = worldPosition.above();
        if (!canReceiveFlux(target)) {
            target = worldPosition.offset(
                    level.random.nextInt(3) - 1,
                    level.random.nextInt(3) - 1,
                    level.random.nextInt(3) - 1);
        }
        if (!canReceiveFlux(target)) return;
        BlockState existing = level.getBlockState(target);
        if (existing.getBlock() instanceof AbstractFluxBlock) {
            int concentration = existing.getValue(
                    AbstractFluxBlock.LEVEL);
            if (concentration < 7) {
                level.setBlock(target, existing.setValue(
                        AbstractFluxBlock.LEVEL, concentration + 1), 3);
            }
        } else if (level.isEmptyBlock(target)) {
            BlockState flux = (level.random.nextBoolean()
                    ? thaumcraft.common.registry.ModBlocks.FLUX_GAS
                    : thaumcraft.common.registry.ModBlocks.FLUX_GOO)
                    .get().defaultBlockState();
            level.setBlock(target, flux, 3);
        }
    }

    private boolean canReceiveFlux(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return level.isEmptyBlock(pos)
                || state.getBlock() instanceof AbstractFluxBlock;
    }

    private void syncLevel() {
        setChanged();
        if (level != null) {
            int visual = water == 0 ? 0 : Math.max(1, (water * 3 + CAPACITY - 1) / CAPACITY);
            BlockState state = getBlockState();
            if (state.hasProperty(BlockCrucible.LEVEL)
                    && state.getValue(BlockCrucible.LEVEL) != visual) {
                level.setBlock(worldPosition, state.setValue(BlockCrucible.LEVEL, visual), 3);
            }
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putShort("Heat", heat);
        tag.putInt("Water", water);
        aspects.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        heat = tag.getShort("Heat");
        water = Math.max(0, Math.min(CAPACITY, tag.getInt("Water")));
        aspects = new AspectList();
        aspects.readFromNBT(tag);
    }
}
