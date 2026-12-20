package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.entity.AuroraGlider;
import com.wtz.createwinter.entity.ColdAirHovercraft;
import com.wtz.createwinter.entity.GlacierDrill;
import com.wtz.createwinter.entity.IceSkiff;
import com.wtz.createwinter.entity.SnowCrawler;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class WinterVehicleRenderer extends EntityRenderer<ColdAirHovercraft> {
    private static final ResourceLocation SKIFF = CreateWinter.asResource("textures/entity/ice_skiff.png");
    private static final ResourceLocation CRAWLER = CreateWinter.asResource("textures/entity/snow_crawler.png");
    private static final ResourceLocation DRILL = CreateWinter.asResource("textures/entity/glacier_drill.png");
    private static final ResourceLocation GLIDER = CreateWinter.asResource("textures/entity/aurora_glider.png");

    public WinterVehicleRenderer(EntityRendererProvider.Context a) {
        super(a);
        shadowRadius = 0.8f;
    }

    @Override
    public void render(ColdAirHovercraft a, float b, float c, PoseStack d, MultiBufferSource e, int f) {
        ResourceLocation t = getTextureLocation(a);
        VertexConsumer h = e.getBuffer(RenderType.entityCutoutNoCull(t));
        d.pushPose();
        if (a instanceof IceSkiff) {
            float g = (float) Math.sin((a.tickCount + c) * 0.18f) * 0.025f;
            d.translate(0, 0.09f + g, 0);
            BoxRender.box(d, h, -0.62f, 0.0f, -1.35f, 0.62f, 0.22f, 1.35f, 200, 240, 255, f);
            BoxRender.box(d, h, -0.40f, 0.22f, -0.85f, 0.40f, 0.42f, 0.35f, 120, 190, 230, f);
            BoxRender.box(d, h, -0.48f, 0.42f, -0.20f, 0.48f, 0.70f, -0.08f, 170, 230, 245, f);
            BoxRender.box(d, h, -0.66f, 0.04f, -1.45f, 0.66f, 0.16f, -1.20f, 90, 150, 200, f);
            BoxRender.box(d, h, -0.55f, 0.22f, 0.55f, -0.42f, 0.32f, 1.15f, 230, 170, 90, f);
            BoxRender.box(d, h, 0.42f, 0.22f, 0.55f, 0.55f, 0.32f, 1.15f, 230, 170, 90, f);
        } else if (a instanceof SnowCrawler) {
            d.translate(0, 0.05f, 0);
            BoxRender.box(d, h, -0.85f, 0.05f, -1.35f, -0.55f, 0.38f, 1.35f, 70, 78, 90, f);
            BoxRender.box(d, h, 0.55f, 0.05f, -1.35f, 0.85f, 0.38f, 1.35f, 70, 78, 90, f);
            BoxRender.box(d, h, -0.60f, 0.34f, -1.15f, 0.60f, 0.72f, 1.15f, 190, 110, 60, f);
            BoxRender.box(d, h, -0.50f, 0.72f, -0.55f, 0.50f, 1.12f, 0.35f, 165, 92, 50, f);
            BoxRender.box(d, h, -0.42f, 0.82f, -0.57f, 0.42f, 1.04f, -0.53f, 220, 235, 245, f);
            BoxRender.box(d, h, -0.44f, 0.72f, 0.35f, 0.44f, 0.95f, 0.98f, 110, 70, 45, f);
            BoxRender.box(d, h, -0.34f, 0.38f, -1.42f, 0.34f, 0.62f, -1.16f, 230, 200, 120, f);
        } else if (a instanceof GlacierDrill) {
            d.translate(0, 0.06f, 0);
            BoxRender.box(d, h, -0.78f, 0.08f, -1.10f, 0.78f, 0.52f, 1.05f, 120, 135, 155, f);
            BoxRender.box(d, h, -0.58f, 0.52f, -0.40f, 0.58f, 0.95f, 0.55f, 155, 170, 190, f);
            BoxRender.box(d, h, -0.44f, 0.62f, -0.43f, 0.44f, 0.88f, -0.39f, 130, 220, 250, f);
            BoxRender.box(d, h, -0.32f, 0.22f, -1.72f, 0.32f, 0.52f, -1.05f, 190, 200, 215, f);
            BoxRender.box(d, h, -0.18f, 0.30f, -2.08f, 0.18f, 0.44f, -1.70f, 230, 240, 250, f);
            BoxRender.box(d, h, -0.60f, 0.0f, -0.90f, -0.36f, 0.08f, 0.95f, 60, 68, 80, f);
            BoxRender.box(d, h, 0.36f, 0.0f, -0.90f, 0.60f, 0.08f, 0.95f, 60, 68, 80, f);
            BoxRender.box(d, h, -0.46f, 0.52f, 0.55f, 0.46f, 0.72f, 0.95f, 90, 100, 115, f);
        } else if (a instanceof AuroraGlider) {
            d.translate(0, 0.18f, 0);
            BoxRender.box(d, h, -0.34f, 0.0f, -0.75f, 0.34f, 0.24f, 0.95f, 140, 190, 235, f);
            BoxRender.box(d, h, -1.75f, 0.05f, -0.35f, 1.75f, 0.14f, 0.35f, 185, 130, 230, f);
            BoxRender.box(d, h, -1.75f, 0.1f, 0.35f, -1.45f, 0.32f, 0.55f, 120, 230, 200, f);
            BoxRender.box(d, h, 1.45f, 0.1f, 0.35f, 1.75f, 0.32f, 0.55f, 120, 230, 200, f);
            BoxRender.box(d, h, -0.22f, 0.24f, -0.30f, 0.22f, 0.48f, 0.25f, 235, 245, 255, f);
            BoxRender.box(d, h, -0.55f, 0.08f, 0.85f, 0.55f, 0.20f, 0.95f, 210, 160, 245, f);
            if (a instanceof AuroraGlider g && g.isLifting()) {
                BoxRender.box(d, h, -0.45f, -0.02f, -0.55f, -0.30f, 0.12f, 0.55f, 120, 240, 255, f);
                BoxRender.box(d, h, 0.30f, -0.02f, -0.55f, 0.45f, 0.12f, 0.55f, 120, 240, 255, f);
            }
        } else {
            BoxRender.box(d, h, -0.72f, 0.0f, -0.72f, 0.72f, 0.16f, 0.72f, 160, 225, 255, f);
        }
        d.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(ColdAirHovercraft a) {
        if (a instanceof IceSkiff) return SKIFF;
        if (a instanceof SnowCrawler) return CRAWLER;
        if (a instanceof GlacierDrill) return DRILL;
        if (a instanceof AuroraGlider) return GLIDER;
        return SKIFF;
    }
}
