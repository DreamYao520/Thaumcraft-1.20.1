package thaumcraft.client.renderers.entity;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.entities.monster.EntityTaintCreeper;
import thaumcraft.common.entities.monster.EntityTaintSpider;
import thaumcraft.common.entities.monster.EntityThaumicSlime;
import thaumcraft.common.entities.monster.TaintedAnimals;

/**
 * Thin 1.20 renderer adapters around Mojang's models.  The entity textures are
 * the authorised TC4 originals, so their appearance stays recognisable while
 * animation and model ownership remain compatible with the modern client.
 */
public final class TaintedMobRenderers {
    private TaintedMobRenderers() {
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(
                Thaumcraft.MODID, "textures/entity/" + name + ".png");
    }

    public static final class ThaumicSlime
            extends MobRenderer<EntityThaumicSlime,
                    SlimeModel<EntityThaumicSlime>> {
        public ThaumicSlime(EntityRendererProvider.Context context) {
            super(context,
                    new SlimeModel<>(context.bakeLayer(
                            ModelLayers.SLIME_OUTER)), 0.25F);
        }

        @Override
        public ResourceLocation getTextureLocation(EntityThaumicSlime entity) {
            return texture("tslime");
        }
    }

    public static final class TaintSpider
            extends MobRenderer<EntityTaintSpider,
                    SpiderModel<EntityTaintSpider>> {
        public TaintSpider(EntityRendererProvider.Context context) {
            super(context,
                    new SpiderModel<>(context.bakeLayer(
                            ModelLayers.SPIDER)), 0.8F);
        }

        @Override
        public ResourceLocation getTextureLocation(EntityTaintSpider entity) {
            return texture("taint_spider");
        }
    }

    public static final class TaintedCreeper
            extends MobRenderer<EntityTaintCreeper,
                    CreeperModel<EntityTaintCreeper>> {
        public TaintedCreeper(EntityRendererProvider.Context context) {
            super(context,
                    new CreeperModel<>(context.bakeLayer(
                            ModelLayers.CREEPER)), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(EntityTaintCreeper entity) {
            return texture("creeper");
        }
    }

    public static final class TaintedCow
            extends MobRenderer<TaintedAnimals.TaintedCow,
                    CowModel<TaintedAnimals.TaintedCow>> {
        public TaintedCow(EntityRendererProvider.Context context) {
            super(context,
                    new CowModel<>(context.bakeLayer(ModelLayers.COW)), 0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(
                TaintedAnimals.TaintedCow entity) {
            return texture("cow");
        }
    }

    public static final class TaintedPig
            extends MobRenderer<TaintedAnimals.TaintedPig,
                    PigModel<TaintedAnimals.TaintedPig>> {
        public TaintedPig(EntityRendererProvider.Context context) {
            super(context,
                    new PigModel<>(context.bakeLayer(ModelLayers.PIG)), 0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(
                TaintedAnimals.TaintedPig entity) {
            return texture("pig");
        }
    }

    public static final class TaintedSheep
            extends MobRenderer<TaintedAnimals.TaintedSheep,
                    SheepModel<TaintedAnimals.TaintedSheep>> {
        public TaintedSheep(EntityRendererProvider.Context context) {
            super(context,
                    new SheepModel<>(context.bakeLayer(ModelLayers.SHEEP)),
                    0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(
                TaintedAnimals.TaintedSheep entity) {
            return texture("sheep");
        }
    }

    public static final class TaintedChicken
            extends MobRenderer<TaintedAnimals.TaintedChicken,
                    ChickenModel<TaintedAnimals.TaintedChicken>> {
        public TaintedChicken(EntityRendererProvider.Context context) {
            super(context,
                    new ChickenModel<>(context.bakeLayer(
                            ModelLayers.CHICKEN)), 0.3F);
        }

        @Override
        public ResourceLocation getTextureLocation(
                TaintedAnimals.TaintedChicken entity) {
            return texture("chicken");
        }
    }
}
