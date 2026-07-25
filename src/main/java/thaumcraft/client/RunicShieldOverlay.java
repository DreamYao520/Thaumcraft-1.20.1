package thaumcraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;

@Mod.EventBusSubscriber(
        modid = Thaumcraft.MODID,
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RunicShieldOverlay {
    private RunicShieldOverlay() {
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        PlayerKnowledgeApi.get(minecraft.player).ifPresent(knowledge -> {
            if (knowledge.getRunicChargeMax() <= 0) {
                return;
            }
            Component text = Component.translatable(
                    "hud.thaumcraft.runic_shield",
                    knowledge.getRunicCharge(),
                    knowledge.getRunicChargeMax());
            int x = event.getWindow().getGuiScaledWidth()
                    - minecraft.font.width(text) - 8;
            int y = event.getWindow().getGuiScaledHeight() - 28;
            event.getGuiGraphics().drawString(
                    minecraft.font, text, x, y, 0xAA66FF, true);
        });
    }
}
