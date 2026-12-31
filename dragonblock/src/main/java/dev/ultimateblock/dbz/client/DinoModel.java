package dev.ultimateblock.dbz.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Modelo propio de raptor: cuerpo horizontal, cabeza con mandíbula, cola y patas. */
public class DinoModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart rightLeg, leftLeg, tail, head;

    public DinoModel(ModelPart root) {
        super(root);
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
        tail = root.getChild("tail");
        head = root.getChild("head");
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -5, -8, 12, 10, 16),
                PartPose.offset(0, 9, 0));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 30).addBox(-4, -6, -10, 8, 7, 10), PartPose.offset(0, 6, -8));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(36, 30).addBox(-3, 1, -9, 6, 2, 8), PartPose.ZERO);
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 47).addBox(-2, -2, 0, 4, 4, 13),
                PartPose.offset(0, 7, 8));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(40, 42).addBox(-2, 0, -2, 4, 11, 5),
                PartPose.offset(-5, 13, 2));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(40, 42).addBox(-2, 0, -2, 4, 11, 5),
                PartPose.offset(5, 13, 2));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        float walk = state.walkAnimationPos * 0.66f, speed = state.walkAnimationSpeed;
        rightLeg.xRot = Mth.cos(walk) * 1.2f * speed;
        leftLeg.xRot = -rightLeg.xRot;
        tail.yRot = Mth.sin(state.ageInTicks * 0.15f) * 0.3f;
        head.xRot = Mth.sin(state.ageInTicks * 0.08f) * 0.08f;
    }
}
