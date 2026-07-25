package thaumcraft.common.items;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import thaumcraft.client.ClientScreenOpener;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import thaumcraft.common.lib.research.ResearchService;
import thaumcraft.common.registry.ModSounds;

public final class ItemThaumonomicon extends Item {
    public ItemThaumonomicon(Properties properties) {
        super(properties.rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT,
                    () -> () -> ClientScreenOpener.openThaumonomicon());
        } else if (player instanceof ServerPlayer serverPlayer) {
            ResearchService.complete(serverPlayer, "THAUMONOMICON");
            PlayerKnowledgeApi.sync(serverPlayer);
            level.playSound(
                    null,
                    player.blockPosition(),
                    ModSounds.PAGE.get(),
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
