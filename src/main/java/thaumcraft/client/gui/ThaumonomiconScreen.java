package thaumcraft.client.gui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;

public final class ThaumonomiconScreen extends Screen {
    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(
                    "thaumcraft", "textures/gui/gui_researchbook.png");
    private static final int WIDTH = 256;
    private static final int HEIGHT = 190;
    private static final int ENTRIES_PER_PAGE = 10;

    private int page;

    public ThaumonomiconScreen() {
        super(Component.translatable("screen.thaumcraft.thaumonomicon"));
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick) {
        renderBackground(graphics);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        graphics.blit(BACKGROUND, left, top, 0, 0, WIDTH, HEIGHT, 256, 256);
        graphics.drawCenteredString(font, title, width / 2, top + 12, 0x3C2415);

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        PlayerKnowledgeApi.get(minecraft.player).ifPresent(knowledge -> {
            List<Aspect> discovered = new ArrayList<>();
            for (Aspect aspect : Aspect.values()) {
                if (knowledge.hasDiscoveredAspect(aspect.getTag())) {
                    discovered.add(aspect);
                }
            }
            discovered.sort(Comparator.comparing(Aspect::getTag));
            List<String> research = knowledge.getCompletedResearch().stream()
                    .sorted()
                    .toList();
            int totalPages = Math.max(
                    1,
                    Math.max(
                            (discovered.size() + ENTRIES_PER_PAGE - 1)
                                    / ENTRIES_PER_PAGE,
                            (research.size() + ENTRIES_PER_PAGE - 1)
                                    / ENTRIES_PER_PAGE));
            page = Math.min(page, totalPages - 1);

            graphics.drawString(
                    font,
                    Component.translatable(
                            "screen.thaumcraft.thaumonomicon.aspects",
                            discovered.size(),
                            Aspect.values().size()),
                    left + 24,
                    top + 30,
                    0x3C2415,
                    false);
            graphics.drawString(
                    font,
                    Component.translatable(
                            "screen.thaumcraft.thaumonomicon.research",
                            knowledge.getCompletedResearch().size()),
                    left + 136,
                    top + 30,
                    0x3C2415,
                    false);

            int start = page * ENTRIES_PER_PAGE;
            int end = Math.min(discovered.size(), start + ENTRIES_PER_PAGE);
            for (int index = start; index < end; index++) {
                Aspect aspect = discovered.get(index);
                int row = index - start;
                int x = left + 24;
                int y = top + 48 + row * 12;
                graphics.blit(
                        aspect.getImage(),
                        x,
                        y,
                        10,
                        10,
                        0,
                        0,
                        32,
                        32,
                        32,
                        32);
                graphics.drawString(
                        font,
                        Component.translatable(aspect.getTranslationKey())
                                .append("  " + knowledge.getAspectPool(aspect.getTag())),
                        x + 14,
                        y + 1,
                        0xFF000000 | aspect.getColor(),
                        false);
            }
            int researchEnd = Math.min(
                    research.size(), start + ENTRIES_PER_PAGE);
            for (int index = start; index < researchEnd; index++) {
                int y = top + 48 + (index - start) * 12;
                graphics.drawString(
                        font,
                        Component.translatable("tc.research_name." + research.get(index)),
                        left + 136,
                        y + 1,
                        0x3C2415,
                        false);
            }
            graphics.drawCenteredString(
                    font,
                    Component.translatable(
                            "screen.thaumcraft.thaumonomicon.page",
                            page + 1,
                            totalPages),
                    width / 2,
                    top + 174,
                    0x3C2415);
        });
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double delta) {
        if (delta > 0) {
            page = Math.max(0, page - 1);
        } else if (delta < 0) {
            page++;
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
