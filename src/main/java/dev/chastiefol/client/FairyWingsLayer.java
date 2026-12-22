package dev.chastiefol.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.chastiefol.ChastiefolMod;
import dev.chastiefol.content.ModContent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class FairyWingsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ChastiefolMod.MOD_ID, "textures/entity/fairy_wings.png");
    private final FairyWingsModel model;

    public FairyWingsLayer(PlayerRenderer parent, net.minecraft.client.model.geom.ModelPart bakedLayer) {
        super(parent);
        this.model = new FairyWingsModel(bakedLayer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        boolean holdingChastiefol = player.getMainHandItem().is(ModContent.CHASTIEFOL.get())
                || player.getOffhandItem().is(ModContent.CHASTIEFOL.get());
        if (!player.getAbilities().flying || !holdingChastiefol || player.isInvisible()) return;

        model.setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.0D, 0.10D);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                0.72F, 0.90F, 1.0F, 0.92F);
        poseStack.popPose();
    }
}
