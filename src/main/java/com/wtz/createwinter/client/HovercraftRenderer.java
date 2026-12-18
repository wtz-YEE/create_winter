package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.entity.ColdAirHovercraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class HovercraftRenderer extends EntityRenderer<ColdAirHovercraft> {
    private static final ResourceLocation TEXTURE = CreateWinter.asResource("textures/entity/cold_air_hovercraft.png");

    public HovercraftRenderer(EntityRendererProvider.Context a) {
        super(a);
    }

    @Override
    public void render(ColdAirHovercraft a, float b, float c, PoseStack d, MultiBufferSource e, int f) {
        d.pushPose();
        float g = (float) Math.sin((a.tickCount + c) * 0.15f) * 0.02f;
        d.translate(0, 0.06f + g, 0);
        VertexConsumer h = e.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        BoxRender.box(d, h, -0.72f, 0.0f, -0.72f, 0.72f, 0.16f, 0.72f, 160, 225, 255, f);
        BoxRender.box(d, h, -0.62f, -0.08f, -0.62f, -0.4f, 0.02f, -0.4f, 110, 170, 230, f);
        BoxRender.box(d, h, 0.4f, -0.08f, -0.62f, 0.62f, 0.02f, -0.4f, 110, 170, 230, f);
        BoxRender.box(d, h, -0.62f, -0.08f, 0.4f, -0.4f, 0.02f, 0.62f, 110, 170, 230, f);
        BoxRender.box(d, h, 0.4f, -0.08f, 0.4f, 0.62f, 0.02f, 0.62f, 110, 170, 230, f);
        BoxRender.box(d, h, -0.3f, 0.16f, -0.3f, 0.3f, 0.24f, 0.3f, 190, 240, 255, f);
        d.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(ColdAirHovercraft a) {
        return TEXTURE;
    }
}