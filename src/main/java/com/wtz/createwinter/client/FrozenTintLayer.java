package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class FrozenTintLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private final LivingEntityRenderer<T, ? extends EntityModel<T>> renderer;

    @SuppressWarnings("unchecked")
    public FrozenTintLayer(LivingEntityRenderer<T, ? extends EntityModel<T>> a) {
        super((RenderLayerParent<T, M>) a);
        renderer = a;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void render(PoseStack a, MultiBufferSource b, int c, T d, float e, float f, float g, float h, float i, float j) {
        if (d.getTicksFrozen() <= 0 || d.isInvisible()) return;
        ResourceLocation k = renderer.getTextureLocation(d);
        float l = Math.min(1f, d.getTicksFrozen() / 140f);
        VertexConsumer m = b.getBuffer(RenderType.entityTranslucent(k));
        EntityModel<T> n = (EntityModel<T>) getParentModel();
        n.renderToBuffer(a, m, c, OverlayTexture.NO_OVERLAY, 0.45f, 0.78f, 1f, 0.25f + l * 0.35f);
    }
}