package dev.chastiefol.client;

import dev.chastiefol.ChastiefolMod;
import dev.chastiefol.item.ChastiefolItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public final class ChastiefolGeoModel extends GeoModel<ChastiefolItem> {
    private static final ResourceLocation MODEL = new ResourceLocation(ChastiefolMod.MOD_ID, "geo/chastiefol.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(ChastiefolMod.MOD_ID, "textures/item/chastiefol.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(ChastiefolMod.MOD_ID, "animations/chastiefol.animation.json");
    private static final String[] FORM_BONES = {"form_spear", "form_guardian", "form_fossil", "form_sunflower", "form_increase", "form_cloth", "form_luminosity", "form_pollen"};

    @Override
    public ResourceLocation getModelResource(ChastiefolItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ChastiefolItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ChastiefolItem animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(ChastiefolItem animatable, long instanceId, AnimationState<ChastiefolItem> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        var stack = animationState.getData(DataTickets.ITEMSTACK);
        int form = stack == null ? 0 : ChastiefolItem.getFormIndex(stack);
        for (int index = 0; index < FORM_BONES.length; index++) {
            var bone = getAnimationProcessor().getBone(FORM_BONES[index]);
            if (bone != null) bone.setHidden(index != form);
        }
    }
}
