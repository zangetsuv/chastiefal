package dev.chastiefol.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Three-dimensional decorative fairy wings for ordinary elytra gliding. */
public final class FairyWingsModel extends EntityModel<AbstractClientPlayer> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation("chastiefol", "fairy_wings"), "main");

    private final ModelPart wings;
    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public FairyWingsModel(ModelPart root) {
        this.wings = root.getChild("wings");
        this.leftWing = wings.getChild("left_wing");
        this.rightWing = wings.getChild("right_wing");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition wings = root.addOrReplaceChild("wings",
                CubeListBuilder.create(), PartPose.offset(0.0F, 1.0F, 2.2F));

        wings.addOrReplaceChild("left_wing",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0.0F, -4.0F, 0.0F, 2.0F, 9.0F, 1.0F)
                        .texOffs(0, 12).addBox(1.0F, -9.0F, 0.0F, 3.0F, 8.0F, 1.0F)
                        .texOffs(12, 12).addBox(3.0F, -12.0F, 0.0F, 3.0F, 8.0F, 1.0F)
                        .texOffs(24, 12).addBox(5.0F, -11.0F, 0.0F, 3.0F, 8.0F, 1.0F)
                        .texOffs(36, 12).addBox(7.0F, -8.0F, 0.0F, 3.0F, 7.0F, 1.0F)
                        .texOffs(48, 12).addBox(9.0F, -5.0F, 0.0F, 3.0F, 6.0F, 1.0F),
                PartPose.offset(1.0F, 0.0F, 0.0F));

        wings.addOrReplaceChild("right_wing",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.0F, -4.0F, 0.0F, 2.0F, 9.0F, 1.0F)
                        .texOffs(0, 12).addBox(-4.0F, -9.0F, 0.0F, 3.0F, 8.0F, 1.0F)
                        .texOffs(12, 12).addBox(-6.0F, -12.0F, 0.0F, 3.0F, 8.0F, 1.0F)
                        .texOffs(24, 12).addBox(-8.0F, -11.0F, 0.0F, 3.0F, 8.0F, 1.0F)
                        .texOffs(36, 12).addBox(-10.0F, -8.0F, 0.0F, 3.0F, 7.0F, 1.0F)
                        .texOffs(48, 12).addBox(-12.0F, -5.0F, 0.0F, 3.0F, 6.0F, 1.0F),
                PartPose.offset(-1.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float flap = Mth.sin(ageInTicks * 0.32F) * 0.16F;
        wings.xRot = 0.08F;
        wings.yRot = 0.0F;
        leftWing.zRot = -0.24F - flap;
        rightWing.zRot = 0.24F + flap;
        leftWing.yRot = -0.10F;
        rightWing.yRot = 0.10F;
        leftWing.xRot = -0.08F;
        rightWing.xRot = -0.08F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        wings.render(poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha);
    }
}