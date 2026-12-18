package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.item.ExoData;
import com.wtz.createwinter.item.ExoTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ExoArmLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE = CreateWinter.asResource("textures/entity/exo_arms.png");
    private static final float[] BASE_Y = {1.4f, 4.7f, 8.0f, 11.3f};

    public ExoArmLayer(PlayerRenderer a) {
        super(a);
    }

    @Override
    public void render(PoseStack a, MultiBufferSource b, int c, AbstractClientPlayer d, float e, float f, float g, float h, float i, float j) {
        ItemStack k = d.getItemBySlot(EquipmentSlot.CHEST);
        if (!ExoData.isExo(k)) return;
        ExoTier l = ExoData.getExo(k).getTier();
        int m = l.getArms();
        int[] n = switch (l) {
            case ANDESITE -> new int[]{150, 205, 240};
            case BRASS -> new int[]{190, 228, 252};
            case STURDY -> new int[]{128, 188, 232};
        };
        int[] o = {44, 108, 152};
        int[] p = {214, 244, 255};
        float q = Mth.sin(d.getAttackAnim(g) * (float) Math.PI);
        float r = Math.max(f, Mth.clamp((float) d.getDeltaMovement().horizontalDistance() * 3.5f, 0f, 1.2f));
        a.pushPose();
        getParentModel().body.translateAndRotate(a);
        a.scale(1f / 16f, 1f / 16f, 1f / 16f);
        VertexConsumer s = b.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        BoxRender.box(a, s, -3.4f, 1.5f, 2.0f, 3.4f, 10.6f, 3.3f, n[0] - 30, n[1] - 30, n[2] - 30, c);
        BoxRender.box(a, s, -2.2f, 2.4f, 3.3f, 2.2f, 9.8f, 3.9f, o[0], o[1], o[2], c);
        BoxRender.box(a, s, -1.0f, 4.2f, 3.8f, 1.0f, 8.0f, 4.4f, p[0], p[1], p[2], c);

        for (int t = 0; t < m; t++) {
            s = b.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            int u = t / 2;
            int v = (t % 2 == 0) ? -1 : 1;
            float w = Mth.cos(h * 0.08f + t * 1.1f);
            float x = Mth.sin(h * 0.11f + t * 0.7f);
            float y = Mth.cos(e * 0.6662f + t * 0.9f) * r;
            a.pushPose();
            a.translate(v * 4.3f, BASE_Y[u], 3.4f);
            a.mulPose(Axis.ZP.rotationDegrees(v * -(76f + w * 6f + y * 8f)));
            a.mulPose(Axis.YP.rotationDegrees(v * (22f + x * 4f)));
            a.mulPose(Axis.XP.rotationDegrees(-24f + w * 11f + y * 26f - q * 62f));

            BoxRender.box(a, s, -1.45f, -1.25f, -1.45f, 1.45f, 0.9f, 1.45f, o[0], o[1], o[2], c);
            BoxRender.box(a, s, -1.05f, 0f, -1.05f, 1.05f, 4.3f, 1.05f, n[0], n[1], n[2], c);
            BoxRender.box(a, s, -0.5f, 0.5f, -1.18f, 0.5f, 3.5f, -1.05f, p[0], p[1], p[2], c);

            a.translate(0f, 4.3f, 0f);
            a.mulPose(Axis.XP.rotationDegrees(16f + y * 20f + w * 9f + q * 38f));
            a.mulPose(Axis.ZP.rotationDegrees(v * (6f + x * 4f)));
            BoxRender.box(a, s, -1.15f, -0.4f, -1.15f, 1.15f, 0.65f, 1.15f, o[0], o[1], o[2], c);
            BoxRender.box(a, s, -0.82f, 0.45f, -0.82f, 0.82f, 3.6f, 0.82f, n[0], n[1], n[2], c);
            BoxRender.box(a, s, -0.4f, 0.9f, -0.95f, 0.4f, 3.2f, -0.82f, p[0], p[1], p[2], c);

            a.translate(0f, 3.6f, 0f);
            a.mulPose(Axis.XP.rotationDegrees(-10f));
            BoxRender.box(a, s, -0.95f, 0f, -0.95f, 0.95f, 0.8f, 0.95f, o[0], o[1], o[2], c);
            BoxRender.box(a, s, -0.92f, 0.75f, -0.72f, -0.22f, 2.2f, 0.72f, p[0], p[1], p[2], c);
            BoxRender.box(a, s, 0.22f, 0.75f, -0.72f, 0.92f, 2.2f, 0.72f, p[0], p[1], p[2], c);

            ItemStack z = ExoData.getArm(k, t);
            if (!z.isEmpty()) {
                a.pushPose();
                a.translate(0f, 1.6f, 0f);
                a.mulPose(Axis.XP.rotationDegrees(180f));
                a.mulPose(Axis.YP.rotationDegrees(30f));
                a.scale(5.2f, 5.2f, 5.2f);
                Minecraft.getInstance().getItemRenderer().renderStatic(z, ItemDisplayContext.FIXED, c, OverlayTexture.NO_OVERLAY, a, b, d.level(), t);
                a.popPose();
            }
            a.popPose();
        }
        a.popPose();
    }
}