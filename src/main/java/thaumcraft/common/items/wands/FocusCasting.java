package thaumcraft.common.items.wands;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraftforge.registries.ForgeRegistries;
import thaumcraft.common.entities.projectile.EntityPrimalOrb;
import thaumcraft.common.items.wands.ItemFocus.Kind;
import thaumcraft.common.lib.events.WardedBlockEvents;

public final class FocusCasting {
    private FocusCasting() {
    }

    public static InteractionResult castOnBlock(
            ItemFocus focus, ItemStack wand, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = context.getClickedPos();
        return switch (focus.getKind()) {
            case EXCAVATION -> excavate(focus, wand, level, player, pos);
            case TRADE -> trade(focus, wand, level, player, pos);
            case WARDING -> ward(focus, wand, (ServerLevel) level, player, pos);
            case PORTABLE_HOLE -> portableHole(
                    focus, wand, (ServerLevel) level, player,
                    pos, context.getClickedFace());
            case FIRE -> ignite(focus, wand, level, player,
                    pos.relative(context.getClickedFace()));
            case FROST -> freeze(focus, wand, level, player, pos);
            default -> InteractionResult.PASS;
        };
    }

    public static boolean castInAir(
            ItemFocus focus, ItemStack wand, Level level,
            Player player, InteractionHand hand) {
        if (focus.getKind() != Kind.PRIMAL) {
            return false;
        }
        if (!level.isClientSide
                && ItemWandCasting.consumeAllVis(
                        wand, primalCost(level), true)) {
            EntityPrimalOrb orb = new EntityPrimalOrb(level, player);
            orb.setItem(ItemWandCasting.getFocusItem(wand));
            orb.shootFromRotation(player, player.getXRot(), player.getYRot(),
                    0.0F, 1.25F, 0.35F);
            level.addFreshEntity(orb);
            level.playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_RESONATE,
                    SoundSource.PLAYERS, 0.7F, 0.8F);
        }
        player.getCooldowns().addCooldown(focus, 500);
        player.swing(hand, true);
        return true;
    }

    public static void castContinuous(
            ItemFocus focus, ItemStack wand, Level level,
            Player player, int remaining) {
        int elapsed = 72000 - remaining;
        int interval = focus.getKind() == Kind.SHOCK ? 10
                : focus.getKind() == Kind.EXCAVATION ? 4 : 2;
        if (level.isClientSide) {
            return;
        }
        if (!consume(wand, focus)) {
            player.stopUsingItem();
            return;
        }
        // TC4 charged continuous foci once per casting tick.  Damage and
        // block work stay throttled separately so packet/effect frequency
        // does not silently reduce their historical vis cost.
        if (elapsed % interval != 0) {
            return;
        }
        if (focus.getKind() == Kind.EXCAVATION) {
            HitResult hit = player.pick(10.0D, 0.0F, false);
            if (hit instanceof BlockHitResult blockHit) {
                destroy(level, player, blockHit.getBlockPos());
            }
            return;
        }
        LivingEntity target = rayEntity(level, player,
                focus.getKind() == Kind.SHOCK ? 16.0D : 12.0D);
        if (target == null) {
            if (focus.getKind() == Kind.FIRE) {
                HitResult hit = player.pick(12.0D, 0.0F, false);
                if (hit instanceof BlockHitResult blockHit) {
                    BlockPos flame = blockHit.getBlockPos()
                            .relative(blockHit.getDirection());
                    if (level.isEmptyBlock(flame)) {
                        level.setBlock(flame,
                                Blocks.FIRE.defaultBlockState(), 3);
                    }
                }
            }
            return;
        }
        switch (focus.getKind()) {
            case FIRE -> {
                target.setSecondsOnFire(4);
                target.hurt(level.damageSources().indirectMagic(player, player),
                        2.0F);
            }
            case FROST -> {
                target.hurt(level.damageSources().indirectMagic(player, player),
                        2.0F);
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                        60, 1));
            }
            case SHOCK -> target.hurt(
                    level.damageSources().indirectMagic(player, player), 4.0F);
            default -> {
            }
        }
        if (level instanceof ServerLevel server) {
            server.sendParticles(
                    focus.getKind() == Kind.FIRE
                            ? ParticleTypes.FLAME
                            : focus.getKind() == Kind.FROST
                                    ? ParticleTypes.SNOWFLAKE
                                    : ParticleTypes.ELECTRIC_SPARK,
                    target.getX(), target.getY(0.5D), target.getZ(),
                    8, 0.25D, 0.25D, 0.25D, 0.02D);
        }
    }

    private static InteractionResult excavate(
            ItemFocus focus, ItemStack wand, Level level,
            Player player, BlockPos pos) {
        if (!consume(wand, focus)) {
            return InteractionResult.FAIL;
        }
        return destroy(level, player, pos)
                ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }

    private static boolean destroy(
            Level level, Player player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0
                || WardedBlockEvents.isWardedByOther(
                        (ServerLevel) level, pos, player)) {
            return false;
        }
        return level.destroyBlock(pos, true, player);
    }

    private static InteractionResult ignite(
            ItemFocus focus, ItemStack wand, Level level,
            Player player, BlockPos pos) {
        if (!level.isEmptyBlock(pos) || !consume(wand, focus)) {
            return InteractionResult.FAIL;
        }
        level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
        return InteractionResult.CONSUME;
    }

    private static InteractionResult freeze(
            ItemFocus focus, ItemStack wand, Level level,
            Player player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        BlockState replacement = state.is(Blocks.WATER)
                ? Blocks.ICE.defaultBlockState()
                : state.is(Blocks.LAVA)
                        ? Blocks.OBSIDIAN.defaultBlockState() : null;
        if (replacement == null || !consume(wand, focus)) {
            return InteractionResult.FAIL;
        }
        level.setBlock(pos, replacement, 3);
        return InteractionResult.CONSUME;
    }

    private static InteractionResult trade(
            ItemFocus focus, ItemStack wand, Level level,
            Player player, BlockPos pos) {
        ItemStack focusStack = ItemWandCasting.getFocusItem(wand);
        if (player.isShiftKeyDown()) {
            ResourceLocation id = ForgeRegistries.BLOCKS.getKey(
                    level.getBlockState(pos).getBlock());
            if (id != null) {
                focusStack.getOrCreateTag().putString("tradeBlock", id.toString());
                ItemWandCasting.setFocus(wand, focusStack);
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable(
                                "message.thaumcraft.focus.trade_selected",
                                level.getBlockState(pos).getBlock()
                                        .getName()),
                        true);
                return InteractionResult.CONSUME;
            }
            return InteractionResult.FAIL;
        }
        if (!focusStack.hasTag()
                || !focusStack.getTag().contains("tradeBlock")) {
            return InteractionResult.FAIL;
        }
        Block replacementBlock = ForgeRegistries.BLOCKS.getValue(
                new ResourceLocation(
                        focusStack.getTag().getString("tradeBlock")));
        if (replacementBlock == null
                || replacementBlock == Blocks.AIR
                || level.getBlockEntity(pos) != null
                || WardedBlockEvents.isWarded((ServerLevel) level, pos)
                || level.getBlockState(pos).getDestroySpeed(level, pos) < 0) {
            return InteractionResult.FAIL;
        }
        int slot = findBlock(player, replacementBlock);
        if (slot < 0 || !consume(wand, focus)) {
            return InteractionResult.FAIL;
        }
        level.destroyBlock(pos, true, player);
        level.setBlock(pos, replacementBlock.defaultBlockState(), 3);
        if (!player.getAbilities().instabuild) {
            player.getInventory().getItem(slot).shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    private static int findBlock(Player player, Block block) {
        for (int slot = 0; slot < player.getInventory().getContainerSize();
                slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.getItem() instanceof BlockItem item
                    && item.getBlock() == block) {
                return slot;
            }
        }
        return -1;
    }

    private static InteractionResult ward(
            ItemFocus focus, ItemStack wand, ServerLevel level,
            Player player, BlockPos pos) {
        if (WardedBlockEvents.isOwnedBy(level, pos, player)) {
            WardedBlockEvents.unward(level, pos);
            return InteractionResult.CONSUME;
        }
        if (WardedBlockEvents.isWarded(level, pos) || !consume(wand, focus)) {
            return InteractionResult.FAIL;
        }
        WardedBlockEvents.ward(level, pos, player);
        return InteractionResult.CONSUME;
    }

    private static InteractionResult portableHole(
            ItemFocus focus, ItemStack wand, ServerLevel level,
            Player player, BlockPos start,
            net.minecraft.core.Direction direction) {
        int opened = thaumcraft.common.blocks.BlockPortableHole.openLine(
                level, start, direction, 8, 120);
        if (opened <= 0) {
            return InteractionResult.FAIL;
        }
        thaumcraft.api.aspects.AspectList scaled = focus.getKind().cost();
        for (var aspect : scaled.getAspects()) {
            scaled.add(aspect,
                    focus.getKind().cost().getAmount(aspect) * (opened - 1));
        }
        if (!ItemWandCasting.consumeAllVis(wand, scaled, false)) {
            thaumcraft.common.blocks.BlockPortableHole.restoreLine(
                    level, start, direction, opened);
            return InteractionResult.FAIL;
        }
        ItemWandCasting.consumeAllVis(wand, scaled, true);
        level.playSound(null, start, SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResult.CONSUME;
    }

    private static boolean consume(ItemStack wand, ItemFocus focus) {
        return ItemWandCasting.consumeAllVis(
                wand, focus.getKind().cost(), true);
    }

    private static thaumcraft.api.aspects.AspectList primalCost(
            Level level) {
        RandomSource random = RandomSource.create(
                level.getGameTime() / 4L);
        var cost = new thaumcraft.api.aspects.AspectList();
        for (var aspect :
                thaumcraft.api.aspects.Aspect.getPrimalAspects()) {
            cost.add(aspect, 50 + random.nextInt(5) * 50);
        }
        return cost;
    }

    private static LivingEntity rayEntity(
            Level level, Player player, double range) {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = start.add(look.scale(range));
        AABB bounds = player.getBoundingBox()
                .expandTowards(look.scale(range)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                level, player, start, end, bounds,
                entity -> entity instanceof LivingEntity
                        && entity.isPickable() && entity != player,
                (float) (range * range));
        Entity entity = hit == null ? null : hit.getEntity();
        return entity instanceof LivingEntity living ? living : null;
    }
}
