package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.wtz.createwinter.CreateWinter;
import com.wtz.createwinter.block.FrostBurnerBlockEntity;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.createmod.catnip.render.SpriteShifter;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FrostBurnerRenderer extends SafeBlockEntityRenderer<FrostBurnerBlockEntity> {
    private static final PartialModel INERT = a("frost_burner/blaze/inert");
    private static final PartialModel IDLE = a("frost_burner/blaze/idle");
    private static final PartialModel ACTIVE = a("frost_burner/blaze/active");
    private static final PartialModel SUPER = a("frost_burner/blaze/super");
    private static final PartialModel SUPER_ACTIVE = a("frost_burner/blaze/super_active");
    private static final PartialModel GOGGLES = a("frost_burner/goggles");
    private static final PartialModel GOGGLES_SMALL = a("frost_burner/goggles_small");
    private static final PartialModel FLAME_MODEL = a("frost_burner/flame");
    private static final PartialModel RODS = a("frost_burner/rods_small");
    private static final PartialModel RODS_2 = a("frost_burner/rods_large");
    private static final PartialModel SUPER_RODS = a("frost_burner/superheated_rods_small");
    private static final PartialModel SUPER_RODS_2 = a("frost_burner/superheated_rods_large");
    private static final SpriteShiftEntry FLAME = b("frost_burner_flame", "frost_burner_flame_scroll");
    private static final SpriteShiftEntry SUPER_FLAME = b("frost_burner_flame", "frost_burner_flame_superheated_scroll");

    public FrostBurnerRenderer(BlockEntityRendererProvider.Context a) {
    }

    @Override
    protected void renderSafe(FrostBurnerBlockEntity a, float b, PoseStack c, MultiBufferSource d, int e, int f) {
        HeatLevel g = a.getHeatLevelForRender();
        if (g == HeatLevel.NONE) return;
        Level h = a.getLevel();
        BlockState i = a.getBlockState();
        float j = a.headAnimation.getValue(b) * .175f;
        float k = AngleHelper.rad(a.getHeadAngle(b));
        boolean l = g.isAtLeast(HeatLevel.FADING);
        boolean m = a.goggles;
        boolean n = j > 0.125f;
        float o = AnimationTickHolder.getRenderTime(h) + (a.hashCode() % 13) * 16f;
        float p = l ? 64 : 16;
        float q = Mth.sin((float) ((o / 16f) % (2 * Math.PI))) / p;
        float r = Mth.sin((float) ((o / 16f + Math.PI) % (2 * Math.PI))) / p;
        float s = Mth.sin((float) ((o / 16f + Math.PI / 2) % (2 * Math.PI))) / p;
        float t = q - (j * .75f);
        VertexConsumer u = d.getBuffer(RenderType.solid());
        VertexConsumer v = d.getBuffer(RenderType.cutoutMipped());
        c.pushPose();
        if (l && n) {
            SpriteShiftEntry w = g == HeatLevel.SEETHING ? SUPER_FLAME : FLAME;
            float x = w.getTarget().getU1() - w.getTarget().getU0();
            float y = w.getTarget().getV1() - w.getTarget().getV0();
            float z = 1 / 32f + 1 / 64f * g.ordinal();
            double aa = z * o;
            aa = aa - Math.floor(aa);
            aa = aa * y / 2;
            double ab = z * o / 2;
            ab = ab - Math.floor(ab);
            ab = ab * x / 2;
            SuperByteBuffer ac = CachedBuffers.partial(FLAME_MODEL, i);
            ac.shiftUVScrolling(w, (float) ab, (float) aa);
            draw(ac, k, c, v);
        }
        PartialModel ad = getBlazeModel(g, n);
        SuperByteBuffer ae = CachedBuffers.partial(ad, i);
        ae.translate(0, t, 0);
        draw(ae, k, c, u);
        if (m) {
            PartialModel af = ad == INERT ? GOGGLES_SMALL : GOGGLES;
            SuperByteBuffer ag = CachedBuffers.partial(af, i);
            ag.translate(0, t + 8 / 16f, 0);
            draw(ag, k, c, u);
        }
        if (l) {
            PartialModel ah = g == HeatLevel.SEETHING ? SUPER_RODS : RODS;
            PartialModel ai = g == HeatLevel.SEETHING ? SUPER_RODS_2 : RODS_2;
            SuperByteBuffer aj = CachedBuffers.partial(ah, i);
            aj.translate(0, r + j + .125f, 0).light(LightTexture.FULL_BRIGHT).renderInto(c, u);
            SuperByteBuffer ak = CachedBuffers.partial(ai, i);
            ak.translate(0, s + j - 3 / 16f, 0).light(LightTexture.FULL_BRIGHT).renderInto(c, u);
        }
        c.popPose();
    }

    private static PartialModel getBlazeModel(HeatLevel a, boolean b) {
        if (a.isAtLeast(HeatLevel.SEETHING)) return b ? SUPER_ACTIVE : SUPER;
        if (a.isAtLeast(HeatLevel.FADING)) return b && a.isAtLeast(HeatLevel.KINDLED) ? ACTIVE : IDLE;
        return INERT;
    }

    private static void draw(SuperByteBuffer a, float b, PoseStack c, VertexConsumer d) {
        a.rotateCentered(b, Direction.UP).light(LightTexture.FULL_BRIGHT).renderInto(c, d);
    }

    private static PartialModel a(String a) {
        return PartialModel.of(new ResourceLocation(CreateWinter.MODID, "block/" + a));
    }

    private static SpriteShiftEntry b(String a, String b) {
        return SpriteShifter.get(new ResourceLocation(CreateWinter.MODID, "block/" + a), new ResourceLocation(CreateWinter.MODID, "block/" + b));
    }
}