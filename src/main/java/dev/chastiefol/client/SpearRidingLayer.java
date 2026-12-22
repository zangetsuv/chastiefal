package dev.chastiefol.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.chastiefol.content.ModContent;
import dev.chastiefol.item.ChastiefolItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class SpearRidingLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final String FORM_TAG = "ChastiefolForm";
    private final ItemStack displayStack = new ItemStack(ModContent.CHASTIEFOL.get());

    public SpearRidingLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ItemStack held = player.getMainHandItem();
        if (!held.is(ModContent.CHASTIEFOL.get()) || !player.getAbilities().flying || player.isCreative() || player.isSpectator()) return;

        displayStack.getOrCreateTag().putInt(FORM_TAG, ChastiefolItem.getFormIndex(held));
        poseStack.pushPose();
        poseStack.translate(0.0, -0.05, 0.06);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
        poseStack.scale(0.64f, 0.64f, 0.64f);
        Minecraft.getInstance().getItemRenderer().renderStatic(player, displayStack, ItemDisplayContext.FIXED,
                false, poseStack, buffers, player.level(), packedLight,
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, player.getId());
        poseStack.popPose();
    }
}
