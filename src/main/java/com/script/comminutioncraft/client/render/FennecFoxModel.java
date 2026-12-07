package com.script.comminutioncraft.client.render;

import java.util.List;
import com.script.comminutioncraft.common.entity.FennecFox;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The Fennec Fox (owner-approved preview design/previews/fennec_fox.png): head 6x5x5 with a 3x2x2 snout and two big
 * 3x5x1 ears tilted out, body 6x5x9, legs 2x4x2, a 3x3x8 tail hanging back and down. Texture 64 x 32, box UV.
 */
public class FennecFoxModel extends AgeableListModel<FennecFox> {
    /**
     * Model space has y pointing down, so a positive xRot swings a part's far (+z) end UP: the tail needs a negative
     * one to hang back and down.
     */
    private static final float TAIL_DROOP = -0.6F;

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart tail;

    /** Babies: a bigger head on a half-size body (head scaled, 11 down, 1.7 back; like 26.1's BabyModelTransform). */
    public FennecFoxModel(ModelPart root) {
        super(true, 11.0F, 1.7F);
        head = root.getChild("head");
        body = root.getChild("body");
        leftFrontLeg = root.getChild("left_front_leg");
        rightFrontLeg = root.getChild("right_front_leg");
        leftHindLeg = root.getChild("left_hind_leg");
        rightHindLeg = root.getChild("right_hind_leg");
        tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 5.0F, 5.0F), PartPose.offset(0.0F, 15.0F, -5.0F));
        head.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(24, 0).addBox(-1.5F, 0.0F, -7.0F, 3.0F, 2.0F, 2.0F), PartPose.ZERO);
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(34, 0).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, -3.0F, -2.5F, 0.0F, 0.0F, -0.3F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(42, 0).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, -3.0F, -2.5F, 0.0F, 0.0F, 0.3F));
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 10).addBox(-3.0F, -5.0F, -9.0F, 6.0F, 5.0F, 9.0F), PartPose.offset(0.0F, 20.0F, 4.0F));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(30, 10).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F);
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(-2.0F, 20.0F, -3.0F));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(2.0F, 20.0F, -3.0F));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(-2.0F, 20.0F, 3.0F));
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(2.0F, 20.0F, 3.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(40, 16).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 3.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 16.0F, 4.0F, TAIL_DROOP, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return List.of(head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return List.of(body, leftFrontLeg, rightFrontLeg, leftHindLeg, rightHindLeg, tail);
    }

    @Override
    public void setupAnim(FennecFox fox, float walkPos, float walkSpeed, float ageInTicks, float headYaw, float headPitch) {
        // 1.21.1 models keep last frame's pose: start from the rest pose (26.1 resets it itself)
        for (ModelPart part : List.of(head, body, leftFrontLeg, rightFrontLeg, leftHindLeg, rightHindLeg, tail)) {
            part.resetPose();
        }
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        float walk = walkPos * 0.6662F;
        float speed = walkSpeed;
        leftHindLeg.xRot = Mth.cos(walk) * 1.4F * speed;
        rightHindLeg.xRot = Mth.cos(walk + Mth.PI) * 1.4F * speed;
        leftFrontLeg.xRot = Mth.cos(walk + Mth.PI) * 1.4F * speed;
        rightFrontLeg.xRot = Mth.cos(walk) * 1.4F * speed;
        // the tail sways as it walks, and a little when it stands
        tail.yRot = Mth.cos(walk) * 0.4F * speed + Mth.sin(ageInTicks * 0.08F) * 0.06F;
        if (fox.isInSittingPose()) {
            sit();
        }
    }

    /**
     * Sitting: the body tips up but drops with it, so its front stays on the front legs and the hips sit on the ground
     * (tipping it up from the hips alone left a gap above the front legs); the head moves back and down onto the raised
     * chest (tipped up, the chest ends 2-3 px behind where the standing head is, so it hung in front of it); the hind
     * legs fold under the hips and the tail lies behind on the ground.
     */
    private void sit() {
        body.xRot = -0.4F; // front up (a positive tilt dips the chest into the ground and leaves the head floating)
        body.y += 3.5F;
        head.z += 3.0F;
        head.y += 1.0F;
        leftFrontLeg.xRot = 0.0F;
        rightFrontLeg.xRot = 0.0F;
        leftHindLeg.xRot = -1.45F; // feet forward, under the body
        rightHindLeg.xRot = -1.45F;
        leftHindLeg.y += 2.5F;
        rightHindLeg.y += 2.5F;
        tail.y += 3.0F;
        tail.z += 1.5F;
        tail.xRot = -0.05F;
        tail.yRot = 0.0F;
    }
}
