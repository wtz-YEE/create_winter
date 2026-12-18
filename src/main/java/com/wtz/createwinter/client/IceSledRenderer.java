package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.entity.IceSled;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class IceSledRenderer extends EntityRenderer<IceSled> {
    private static final ResourceLocation TEXTURE = CreateWinter.asResource("textures/entity/ice_sled.png");

    public IceSledRenderer(EntityRendererProvider.Context a) {
        super(a);
    }

    @Override
    public void render(IceSled a, float b, float c, PoseStack d, MultiBufferSource e, int f) {
        d.pushPose();
        float g = (float) Math.sin((a.tickCount + c) * 0.18f) * 0.015f;
        d.translate(0, 0.05f + g, 0);
        VertexConsumer h = e.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        BoxRender.box(d, h, -0.6f, 0.0f, -0.9f, 0.6f, 0.12f, 0.9f, 175, 232, 255, f);
        BoxRender.box(d, h, -0.52f, 0.12f, -0.8f, 0.52f, 0.16f, 0.8f, 214, 244, 255, f);
        BoxRender.box(d, h, -0.62f, 0.0f, -0.92f, 0.62f, 0.05f, -0.86f, 76, 150, 214, f);
        BoxRender.box(d, h, -0.62f, 0.0f, 0.86f, 0.62f, 0.05f, 0.92f, 76, 150, 214, f);
        BoxRender.box(d, h, -0.56f, 0.16f, 0.42f, 0.56f, 0.62f, 0.5f, 138, 214, 246, f);
        BoxRender.box(d, h, -0.5f, 0.16f, -0.9f, 0.5f, 0.5f, 0.44f, 190, 236, 255, f);
        if (a.hasChest()) {
            BoxRender.box(d, h, -0.4f, 0.16f, -0.78f, 0.4f, 0.62f, -0.08f, 168, 146, 126, f);
        }
        d.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(IceSled a) {
        return TEXTURE;
    }
}