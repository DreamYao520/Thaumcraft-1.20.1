package thaumcraft.client.gui;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.container.ResearchTableMenu;
import thaumcraft.common.lib.capabilities.PlayerKnowledgeApi;
import thaumcraft.common.network.ThaumcraftNetwork;

public final class ResearchTableScreen
        extends AbstractContainerScreen<ResearchTableMenu> {
    private static final int COLUMNS = 6;
    private static final int CELL = 24;
    private Aspect first;

    public ResearchTableScreen(
            ResearchTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 224;
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth,
                topPos + imageHeight, 0xE0100B18);
        graphics.fill(leftPos + 8, topPos + 24, leftPos + imageWidth - 8,
                topPos + imageHeight - 8, 0xA0402030);
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 8, 0xE6D7A8, false);
        List<Aspect> aspects = Aspect.values();
        PlayerKnowledgeApi.get(minecraft.player).ifPresent(knowledge -> {
            for (int index = 0; index < aspects.size(); index++) {
                Aspect aspect = aspects.get(index);
                int x = 16 + index % COLUMNS * CELL;
                int y = 30 + index / COLUMNS * CELL;
                boolean known = knowledge.hasDiscoveredAspect(aspect.getTag());
                int amount = knowledge.getAspectPool(aspect.getTag());
                if (aspect == first) {
                    graphics.fill(x - 2, y - 2, x + 18, y + 18, 0xA0FFFFFF);
                }
                graphics.blit(known ? aspect.getImage()
                                : net.minecraft.resources.ResourceLocation
                                .fromNamespaceAndPath("thaumcraft",
                                        "textures/aspects/_unknown.png"),
                        x, y, 0, 0, 16, 16, 16, 16);
                if (known) {
                    graphics.drawString(font, Integer.toString(amount),
                            x + 11, y + 10, amount > 0 ? 0xFFFFFF : 0x777777,
                            true);
                }
            }
        });
    }

    @Override
    public void render(
            GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        int index = cellAt(mouseX, mouseY);
        if (index >= 0 && index < Aspect.values().size()) {
            Aspect aspect = Aspect.values().get(index);
            graphics.renderTooltip(font,
                    Component.translatable(aspect.getTranslationKey()),
                    mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int index = cellAt(mouseX, mouseY);
        if (index >= 0 && index < Aspect.values().size()) {
            Aspect selected = Aspect.values().get(index);
            boolean[] usable = {false};
            PlayerKnowledgeApi.get(minecraft.player).ifPresent(knowledge ->
                    usable[0] = knowledge.hasDiscoveredAspect(selected.getTag())
                            && knowledge.getAspectPool(selected.getTag()) > 0);
            if (usable[0]) {
                if (first == null || first == selected) {
                    first = selected;
                } else {
                    ThaumcraftNetwork.combineAspects(
                            first.getTag(), selected.getTag());
                    first = null;
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int cellAt(double mouseX, double mouseY) {
        int relativeX = (int) mouseX - leftPos - 16;
        int relativeY = (int) mouseY - topPos - 30;
        if (relativeX < 0 || relativeY < 0
                || relativeX % CELL >= 18 || relativeY % CELL >= 18) {
            return -1;
        }
        int column = relativeX / CELL;
        int row = relativeY / CELL;
        return column >= COLUMNS ? -1 : row * COLUMNS + column;
    }
}
