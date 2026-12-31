package dev.ultimateblock.dbz.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ultimateblock.dbz.DbzContent;
import dev.ultimateblock.dbz.DbzMod;
import dev.ultimateblock.dbz.entity.Dinosaur;
import dev.ultimateblock.dbz.entity.Master;
import dev.ultimateblock.dbz.entity.Saibaman;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

final class Renderers {
    private static final ModelLayerLocation DINO = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(DbzMod.MOD_ID, "dinosaurio"), "main");

    private Renderers() {}

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DINO, DinoModel::create);
    }

    static void entities(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(DbzContent.SAIBAMAN.get(), SaibamanRenderer::new);
        event.registerEntityRenderer(DbzContent.MASTER.get(), MasterRenderer::new);
        event.registerEntityRenderer(DbzContent.DINOSAUR.get(), DinoRenderer::new);
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(DbzMod.MOD_ID, "textures/entity/" + name + ".png");
    }

    private static class SaibamanRenderer extends HumanoidMobRenderer<Saibaman, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
        private static final ResourceLocation TEXTURE = texture("saibaman");

        SaibamanRenderer(EntityRendererProvider.Context context) {
            super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        }

        @Override public HumanoidRenderState createRenderState() { return new HumanoidRenderState(); }
        @Override public ResourceLocation getTextureLocation(HumanoidRenderState state) { return TEXTURE; }
        @Override protected void scale(HumanoidRenderState state, PoseStack pose) { pose.scale(0.75f, 0.75f, 0.75f); }
    }

    private static class MasterRenderer extends HumanoidMobRenderer<Master, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
        private static final ResourceLocation TEXTURE = texture("maestro");

        MasterRenderer(EntityRendererProvider.Context context) {
            super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        }

        @Override public HumanoidRenderState createRenderState() { return new HumanoidRenderState(); }
        @Override public ResourceLocation getTextureLocation(HumanoidRenderState state) { return TEXTURE; }
    }

    private static class DinoRenderer extends MobRenderer<Dinosaur, LivingEntityRenderState, DinoModel> {
        private static final ResourceLocation TEXTURE = texture("dinosaurio");

        DinoRenderer(EntityRendererProvider.Context context) {
            super(context, new DinoModel(context.bakeLayer(DINO)), 0.9f);
        }

        @Override public LivingEntityRenderState createRenderState() { return new LivingEntityRenderState(); }
        @Override public ResourceLocation getTextureLocation(LivingEntityRenderState state) { return TEXTURE; }
    }
}
