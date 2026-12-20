package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.item.ExoArmActions;
import com.wtz.createwinter.item.ExoData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = CreateWinter.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ExoFirstPersonArm {
    private static final ResourceLocation TEXTURE = CreateWinter.asResource("textures/entity/exo_arms.png");
    private static float slide;

    public static void tick(Minecraft a) {
        boolean b = ready(a);
        slide += ((b ? 1f : 0f) - slide) * 0.24f;
        if (slide < 0.002f) slide = 0f;
        if (slide > 0.998f) slide = 1f;
    }

    private static boolean ready(Minecraft a) {
        LocalPlayer b = a.player;
        if (b == null || a.screen != null || !b.getMainHandItem().isEmpty()) return false;
        ItemStack c = b.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isPowered(c) || !ExoData.isArmsEnabled(c)) return false;
        if (a.hitResult instanceof BlockHitResult d && d.getType() == HitResult.Type.BLOCK) {
            BlockState e = a.level.getBlockState(d.getBlockPos());
            if (e.isAir() || e.getDestroySpeed(a.level, d.getBlockPos()) < 0) return false;
            List<Integer> f = ExoArmActions.hudCandidates(b, c, d.getBlockPos(), e, a.options.keyShift.isDown());
            return !f.isEmpty();
        }
        return (a.hitResult == null || a.hitResult.getType() == HitResult.Type.MISS) && ExoData.canInject(c, ExoClientForgeEvents.getSelectedArm());
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent a) {
        if (a.getHand() != InteractionHand.MAIN_HAND) return;
        Minecraft b = Minecraft.getInstance();
        LocalPlayer c = b.player;
        if (c == null || !c.getMainHandItem().isEmpty()) return;
        ItemStack d = c.getInventory().armor.get(EquipmentSlot.CHEST.getIndex());
        if (!ExoData.isExo(d) || !ExoData.isArmsEnabled(d)) return;
        if (slide <= 0.01f) return;
        a.setCanceled(true);
        float e = slide * slide * (3f - 2f * slide);
        float f = 1f - e;
        float g = (float) (System.nanoTime() / 1.0e9);
        PoseStack h = a.getPoseStack();
        MultiBufferSource i = a.getMultiBufferSource();
        VertexConsumer j = i.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        int[] k = {128, 188, 232};
        int[] l = {44, 108, 152};
        int[] m = {214, 244, 255};
        h.pushPose();
        h.translate(0.44f + f * 0.85f, -0.38f - f * 0.25f, -0.62f);
        h.mulPose(Axis.ZP.rotationDegrees(25f + (float) Math.sin(g * 1.4f) * 2.4f));
        h.mulPose(Axis.XP.rotationDegrees(-10f));
        h.mulPose(Axis.YP.rotationDegrees(-14f));
        BoxRender.box(h, j, -0.075f, -0.07f, -0.075f, 0.075f, 0.09f, 0.075f, l[0], l[1], l[2], a.getPackedLight());
        BoxRender.box(h, j, -0.055f, 0.09f, -0.055f, 0.055f, 0.36f, 0.055f, k[0], k[1], k[2], a.getPackedLight());
        BoxRender.box(h, j, -0.022f, 0.11f, -0.07f, 0.022f, 0.34f, -0.052f, m[0], m[1], m[2], a.getPackedLight());
        h.translate(0f, 0.36f, 0f);
        h.mulPose(Axis.ZP.rotationDegrees(-16f + (float) Math.sin(g * 1.1f) * 2.2f));
        BoxRender.box(h, j, -0.07f, -0.055f, -0.07f, 0.07f, 0.06f, 0.07f, l[0], l[1], l[2], a.getPackedLight());
        BoxRender.box(h, j, -0.05f, 0.06f, -0.05f, 0.05f, 0.35f, 0.05f, k[0], k[1], k[2], a.getPackedLight());
        BoxRender.box(h, j, -0.02f, 0.08f, -0.064f, 0.02f, 0.33f, -0.048f, m[0], m[1], m[2], a.getPackedLight());
        h.translate(0f, 0.35f, 0f);
        h.mulPose(Axis.XP.rotationDegrees(18f));
        BoxRender.box(h, j, -0.065f, -0.045f, -0.065f, 0.065f, 0.055f, 0.065f, l[0], l[1], l[2], a.getPackedLight());
        BoxRender.box(h, j, -0.055f, 0.055f, -0.04f, -0.015f, 0.2f, 0.04f, m[0], m[1], m[2], a.getPackedLight());
        BoxRender.box(h, j, 0.015f, 0.055f, -0.04f, 0.055f, 0.2f, 0.04f, m[0], m[1], m[2], a.getPackedLight());
        int n = ExoClientForgeEvents.getSelectedArm();
        if (n >= 0 && n < ExoData.getArmCount(d)) {
            ItemStack o = ExoData.getArm(d, n);
            if (!o.isEmpty()) {
                h.pushPose();
                h.translate(0f, 0.24f, 0f);
                h.mulPose(Axis.YP.rotationDegrees(180f));
                h.scale(0.28f, 0.28f, 0.28f);
                b.getItemRenderer().renderStatic(o, ItemDisplayContext.FIXED, a.getPackedLight(), OverlayTexture.NO_OVERLAY, h, i, c.level(), 0);
                h.popPose();
            }
        }
        h.popPose();
    }
}