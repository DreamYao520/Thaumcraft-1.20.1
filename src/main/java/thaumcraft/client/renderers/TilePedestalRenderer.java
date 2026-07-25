package thaumcraft.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.mojang.math.Axis;
import thaumcraft.common.tiles.TilePedestal;

public final class TilePedestalRenderer implements BlockEntityRenderer<TilePedestal> {
    private final ItemRenderer itemRenderer;

    public TilePedestalRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(TilePedestal pedestal, float partialTick,
            PoseStack pose, MultiBufferSource buffers,
            int packedLight, int packedOverlay) {
        ItemStack stack = pedestal.getItem(0);
        if (stack.isEmpty()) return;
        pose.pushPose();
        pose.translate(0.5D, 1.15D, 0.5D);
        long time = pedestal.getLevel() == null ? 0L
                : pedestal.getLevel().getGameTime();
        pose.mulPose(Axis.YP.rotationDegrees((time + partialTick) * 2.0F));
        pose.scale(0.65F, 0.65F, 0.65F);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED,
                packedLight, packedOverlay, pose, buffers,
                pedestal.getLevel(), (int) pedestal.getBlockPos().asLong());
        pose.popPose();
    }
}
