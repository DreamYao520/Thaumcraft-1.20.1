package thaumcraft.common.lib.events;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.items.baubles.RunicBaubleItem;
import thaumcraft.common.items.wands.ItemWandCasting;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import thaumcraft.common.registry.ModSounds;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

@Mod.EventBusSubscriber(
        modid = Thaumcraft.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RunicShieldEvents {
    private static final String TAG_NEXT_RECHARGE =
            "ThaumcraftRunicNextRecharge";
    private static final String TAG_RECHARGE_BLOCKED =
            "ThaumcraftRunicRechargeBlocked";
    private static final String TAG_KINETIC_COOLDOWN =
            "ThaumcraftRunicKineticCooldown";
    private static final String TAG_HEALING_COOLDOWN =
            "ThaumcraftRunicHealingCooldown";
    private static final String TAG_EMERGENCY_COOLDOWN =
            "ThaumcraftRunicEmergencyCooldown";
    private static final int RECHARGE_INTERVAL = 40;
    private static final int CHARGED_INTERVAL_REDUCTION = 10;
    private static final int RECHARGE_DELAY_AFTER_BREAK = 80;
    private static final int VIS_COST = 50;

    private RunicShieldEvents() {
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }

        ShieldEquipment equipment = inspect(player);
        long gameTime = player.level().getGameTime();
        PlayerKnowledgeApi.get(player).ifPresent(knowledge -> {
            int maximum = equipment.maximum();
            int charge = RunicShieldMath.clampCharge(
                    knowledge.getRunicCharge(), maximum);
            boolean changed = charge != knowledge.getRunicCharge()
                    || maximum != knowledge.getRunicChargeMax();
            knowledge.setRunicChargeMax(maximum);

            if (maximum == 0) {
                charge = 0;
            } else if (charge < maximum
                    && gameTime >= player.getPersistentData().getLong(
                            TAG_RECHARGE_BLOCKED)
                    && gameTime >= player.getPersistentData().getLong(
                            TAG_NEXT_RECHARGE)
                    && consumeRechargeVis(player)) {
                charge++;
                int interval = Math.max(
                        1,
                        RECHARGE_INTERVAL
                                - equipment.charged()
                                * CHARGED_INTERVAL_REDUCTION);
                player.getPersistentData().putLong(
                        TAG_NEXT_RECHARGE, gameTime + interval);
                changed = true;
            }

            if (charge != knowledge.getRunicCharge()) {
                knowledge.setRunicCharge(charge);
                changed = true;
            }
            if (changed) {
                PlayerKnowledgeApi.sync(player);
            }
        });
    }

    @SubscribeEvent
    public static void livingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || isEnvironmental(event)) {
            return;
        }

        ShieldEquipment equipment = inspect(player);
        if (equipment.maximum() <= 0) {
            return;
        }
        PlayerKnowledgeApi.get(player).ifPresent(knowledge -> {
            int before = RunicShieldMath.clampCharge(
                    knowledge.getRunicCharge(), equipment.maximum());
            if (before <= 0) {
                return;
            }

            RunicShieldMath.Absorption result =
                    RunicShieldMath.absorb(before, event.getAmount());
            event.setAmount(result.damage());
            int charge = result.charge();
            long gameTime = player.level().getGameTime();
            spawnShieldEffect(player);
            // Publish the depleted value before upgrade effects. Kinetic
            // explosions can cause a nested hurt event and must not absorb
            // the same charge twice.
            knowledge.setRunicCharge(charge);

            if (charge <= 0) {
                player.getPersistentData().putLong(
                        TAG_RECHARGE_BLOCKED,
                        gameTime + RECHARGE_DELAY_AFTER_BREAK);
                triggerKinetic(player, equipment.kinetic(), gameTime);
                triggerHealing(player, equipment.revitalizing(), gameTime);
                charge = triggerEmergency(
                        player, equipment.emergency(),
                        equipment.maximum(), gameTime);
            }

            knowledge.setRunicCharge(charge);
            knowledge.setRunicChargeMax(equipment.maximum());
            PlayerKnowledgeApi.sync(player);
        });
    }

    public static void registerCurios() {
        for (RunicBaubleItem item :
                thaumcraft.common.registry.ModItems.getRunicBaubles()) {
            CuriosApi.registerCurio(item, item);
        }
        var amulet = thaumcraft.common.registry.ModItems.VIS_AMULET.get();
        CuriosApi.registerCurio(amulet, amulet);
    }

    private static ShieldEquipment inspect(Player player) {
        List<SlotResult> equipped = CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findCurios(
                        stack -> stack.getItem() instanceof RunicBaubleItem))
                .orElse(List.of());
        int maximum = 0;
        int charged = 0;
        int revitalizing = 0;
        int kinetic = 0;
        int emergency = 0;
        for (SlotResult result : equipped) {
            RunicBaubleItem item =
                    (RunicBaubleItem) result.stack().getItem();
            maximum += item.getRunicCharge();
            switch (item.getUpgrade()) {
                case CHARGED -> charged++;
                case REVITALIZING -> revitalizing++;
                case KINETIC -> kinetic++;
                case EMERGENCY -> emergency++;
                case NONE -> {
                }
            }
        }
        return new ShieldEquipment(
                maximum, charged, revitalizing, kinetic, emergency);
    }

    private static boolean consumeRechargeVis(Player player) {
        for (int slot = player.getInventory().getContainerSize() - 1;
                slot >= 0; slot--) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (ItemWandCasting.isWand(stack)
                    && ItemWandCasting.consumeVisUnits(
                            stack, Aspect.AIR, Aspect.EARTH,
                            VIS_COST, false)) {
                return ItemWandCasting.consumeVisUnits(
                        stack, Aspect.AIR, Aspect.EARTH,
                        VIS_COST, true);
            }
        }
        return false;
    }

    private static boolean isEnvironmental(LivingHurtEvent event) {
        return event.getSource().is(DamageTypes.IN_FIRE)
                || event.getSource().is(DamageTypes.ON_FIRE)
                || event.getSource().is(DamageTypes.LAVA)
                || event.getSource().is(DamageTypes.DROWN);
    }

    private static void spawnShieldEffect(ServerPlayer player) {
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(
                    ParticleTypes.ENCHANT,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    18, 0.45D, 0.75D, 0.45D, 0.1D);
            level.playSound(
                    null, player.blockPosition(),
                    ModSounds.RUNIC_SHIELD_EFFECT.get(),
                    SoundSource.PLAYERS, 0.65F,
                    1.0F + player.getRandom().nextFloat() * 0.1F);
        }
    }

    private static void triggerKinetic(
            ServerPlayer player, int level, long gameTime) {
        if (level <= 0
                || !cooldownReady(
                        player, TAG_KINETIC_COOLDOWN, gameTime, 400)) {
            return;
        }
        player.level().explode(
                player, player.getX(), player.getY() + 1.0D, player.getZ(),
                1.5F + level * 0.5F, Level.ExplosionInteraction.NONE);
    }

    private static void triggerHealing(
            ServerPlayer player, int level, long gameTime) {
        if (level <= 0
                || !cooldownReady(
                        player, TAG_HEALING_COOLDOWN, gameTime, 400)) {
            return;
        }
        player.addEffect(new MobEffectInstance(
                MobEffects.REGENERATION, 240, level, false, true));
    }

    private static int triggerEmergency(
            ServerPlayer player, int level, int maximum, long gameTime) {
        if (level <= 0
                || !cooldownReady(
                        player, TAG_EMERGENCY_COOLDOWN, gameTime, 1200)) {
            return 0;
        }
        player.level().playSound(
                null, player.blockPosition(),
                ModSounds.RUNIC_SHIELD_CHARGE.get(),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        return Math.min(maximum, 8 * level);
    }

    private static boolean cooldownReady(
            Player player, String key, long gameTime, int cooldown) {
        if (gameTime < player.getPersistentData().getLong(key)) {
            return false;
        }
        player.getPersistentData().putLong(key, gameTime + cooldown);
        return true;
    }

    private record ShieldEquipment(
            int maximum,
            int charged,
            int revitalizing,
            int kinetic,
            int emergency) {
    }
}
