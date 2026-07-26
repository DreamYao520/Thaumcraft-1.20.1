package thaumcraft.client.renderers.entity;

import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.entities.construct.EntityThaumcraftGolem;

public final class ThaumcraftGolemRenderer
        extends MobRenderer<EntityThaumcraftGolem,
                IronGolemModel<EntityThaumcraftGolem>> {
    public ThaumcraftGolemRenderer(
            EntityRendererProvider.Context context) {
        super(context,
                new IronGolemModel<>(
                        context.bakeLayer(ModelLayers.IRON_GOLEM)),
                0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(
            EntityThaumcraftGolem entity) {
        return new ResourceLocation(
                Thaumcraft.MODID,
                "textures/entity/golem_"
                        + entity.getMaterial().path() + ".png");
    }
}
