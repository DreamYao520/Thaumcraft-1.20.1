package thaumcraft.common.items;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.common.lib.research.ItemScanService;
import thaumcraft.common.lib.research.ItemScanService.ItemScanResult;
import thaumcraft.common.lib.research.EntityScanService;
import thaumcraft.common.lib.research.EntityScanService.EntityScanResult;
import thaumcraft.common.lib.research.ResearchService;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import thaumcraft.common.registry.ModSounds;

public final class ItemThaumometer extends Item {
    private static final int USE_DURATION = 25;
    private static final int REQUIRED_USE_TICKS = 20;
    private static final double RANGE = 10.0D;

    public ItemThaumometer(Properties properties) {
        super(properties.rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer
                && ResearchService.complete(serverPlayer, "THAUMOMETER")
                        == ResearchService.CompletionResult.COMPLETED) {
            PlayerKnowledgeApi.sync(serverPlayer);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void onUseTick(
            Level level,
            LivingEntity livingEntity,
            ItemStack stack,
            int remainingUseTicks) {
        if (!level.isClientSide && remainingUseTicks % 2 == 0) {
            level.playSound(
                    null,
                    livingEntity.blockPosition(),
                    ModSounds.CAMERA_TICKS.get(),
                    SoundSource.PLAYERS,
                    0.2F,
                    0.45F + level.random.nextFloat() * 0.1F);
        }
    }

    @Override
    public void releaseUsing(
            ItemStack stack,
            Level level,
            LivingEntity livingEntity,
            int remainingUseTicks) {
        int elapsed = getUseDuration(stack) - remainingUseTicks;
        if (elapsed >= REQUIRED_USE_TICKS && livingEntity instanceof ServerPlayer player) {
            scanTarget(player);
        }
    }

    @Override
    public ItemStack finishUsingItem(
            ItemStack stack,
            Level level,
            LivingEntity livingEntity) {
        if (livingEntity instanceof ServerPlayer player) {
            scanTarget(player);
        }
        return stack;
    }

    private static void scanTarget(ServerPlayer player) {
        ScanTarget target = findTarget(player);
        ScanFeedback feedback;
        if (target.entity() != null) {
            EntityScanResult result = EntityScanService.scan(player, target.entity());
            feedback = new ScanFeedback(
                    result.outcome().name(),
                    result.outcome() == EntityScanService.EntityScanOutcome.SUCCESS);
        } else {
            ItemScanResult result = ItemScanService.scan(player, target.stack());
            feedback = new ScanFeedback(
                    result.outcome().name(),
                    result.outcome() == ItemScanService.ItemScanOutcome.SUCCESS);
        }
        player.level().playSound(
                null,
                player.blockPosition(),
                ModSounds.CAMERA_CLACK.get(),
                SoundSource.PLAYERS,
                0.8F,
                feedback.success() ? 1.0F : 0.7F);
        player.displayClientMessage(
                Component.translatable("message.thaumcraft.scan." +
                        feedback.outcomeName().toLowerCase(java.util.Locale.ROOT)),
                true);
    }

    private static ScanTarget findTarget(ServerPlayer player) {
        Vec3 eyes = player.getEyePosition();
        Vec3 end = eyes.add(player.getViewVector(1.0F).scale(RANGE));
        HitResult blockHit = player.pick(RANGE, 1.0F, true);
        double maxDistanceSquared = blockHit.getType() == HitResult.Type.MISS
                ? RANGE * RANGE
                : eyes.distanceToSqr(blockHit.getLocation());
        AABB search = player.getBoundingBox()
                .expandTowards(player.getViewVector(1.0F).scale(RANGE))
                .inflate(1.0D);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                player,
                eyes,
                end,
                search,
                entity -> entity != player && entity.isPickable() && !entity.isSpectator(),
                maxDistanceSquared);
        if (entityHit != null) {
            Entity entity = entityHit.getEntity();
            if (entity instanceof ItemEntity itemEntity) {
                ItemStack stack = itemEntity.getItem().copy();
                stack.setCount(1);
                return ScanTarget.item(stack);
            }
            return ScanTarget.entity(entity);
        }

        if (!(blockHit instanceof BlockHitResult blockResult)
                || blockHit.getType() != HitResult.Type.BLOCK) {
            return ScanTarget.item(ItemStack.EMPTY);
        }
        BlockPos pos = blockResult.getBlockPos();
        BlockState state = player.level().getBlockState(pos);
        if (state.getFluidState().is(Fluids.WATER)) {
            return ScanTarget.item(new ItemStack(Items.WATER_BUCKET));
        }
        if (state.getFluidState().is(Fluids.LAVA)) {
            return ScanTarget.item(new ItemStack(Items.LAVA_BUCKET));
        }
        ItemStack clone = state.getBlock().getCloneItemStack(player.level(), pos, state);
        if (!clone.isEmpty()) {
            clone.setCount(1);
            return ScanTarget.item(clone);
        }
        Item item = state.getBlock().asItem();
        return ScanTarget.item(
                item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item));
    }

    private record ScanTarget(ItemStack stack, Entity entity) {
        private ScanTarget {
            stack = stack == null ? ItemStack.EMPTY : stack;
        }

        private static ScanTarget item(ItemStack stack) {
            return new ScanTarget(stack, null);
        }

        private static ScanTarget entity(Entity entity) {
            return new ScanTarget(ItemStack.EMPTY, entity);
        }
    }

    private record ScanFeedback(String outcomeName, boolean success) {
    }
}
