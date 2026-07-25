package thaumcraft.common.lib.capabilities;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.research.PlayerKnowledgeInitializer;

public final class PlayerKnowledgeEvents {
    public static final ResourceLocation KEY =
            ResourceLocation.fromNamespaceAndPath(Thaumcraft.MODID, "player_knowledge");

    private PlayerKnowledgeEvents() {
    }

    @Mod.EventBusSubscriber(modid = Thaumcraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void registerCapabilities(RegisterCapabilitiesEvent event) {
            event.register(IPlayerKnowledge.class);
        }
    }

    @Mod.EventBusSubscriber(modid = Thaumcraft.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeBus {
        private ForgeBus() {
        }

        @SubscribeEvent
        public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                PlayerKnowledgeProvider provider = new PlayerKnowledgeProvider();
                event.addCapability(KEY, provider);
                event.addListener(provider::invalidate);
            }
        }

        @SubscribeEvent
        public static void clonePlayer(PlayerEvent.Clone event) {
            event.getOriginal().reviveCaps();
            PlayerKnowledgeApi.get(event.getOriginal()).ifPresent(previous ->
                    PlayerKnowledgeApi.get(event.getEntity()).ifPresent(current ->
                            current.copyFrom(previous)));
            event.getOriginal().invalidateCaps();
        }

        @SubscribeEvent
        public static void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                PlayerKnowledgeApi.get(serverPlayer).ifPresent(knowledge ->
                        PlayerKnowledgeInitializer.initializePrimalAspects(
                                knowledge, serverPlayer.getRandom()));
            }
            sync(event.getEntity());
        }

        @SubscribeEvent
        public static void playerRespawned(PlayerEvent.PlayerRespawnEvent event) {
            sync(event.getEntity());
        }

        @SubscribeEvent
        public static void playerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
            sync(event.getEntity());
        }

        private static void sync(Player player) {
            if (player instanceof ServerPlayer serverPlayer) {
                PlayerKnowledgeApi.sync(serverPlayer);
            }
        }
    }
}
