package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.wtz.createwinter.block.ColdAirMakerBlockEntity;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import com.wtz.createwinter.block.ColdAirMakerBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ColdAirMakerRenderer extends KineticBlockEntityRenderer<ColdAirMakerBlockEntity> {
    public ColdAirMakerRenderer(BlockEntityRendererProvider.Context a) {
        super(a);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(ColdAirMakerBlockEntity a, BlockState b) {
        return CachedBuffers.partialFacing(AllPartialModels.MECHANICAL_PUMP_COG, b);
    }

    @Override
    protected void renderSafe(ColdAirMakerBlockEntity a, float b, PoseStack c, MultiBufferSource d, int e, int f) {
        BlockState g = getRenderedBlockState(a);
        RenderType h = getRenderType(a, g);
        c.pushPose();
        c.translate(0.5, 0.5, 0.5);
        Direction.Axis i = g.getValue(ColdAirMakerBlock.FACING).getAxis();
        if (i == Direction.Axis.X) c.scale(0.36f, 0.78f, 0.78f);
        else if (i == Direction.Axis.Y) c.scale(0.78f, 0.36f, 0.78f);
        else c.scale(0.78f, 0.78f, 0.36f);
        c.translate(-0.5, -0.5, -0.5);
        renderRotatingBuffer(a, getRotatedModel(a, g), c, d.getBuffer(h), e);
        c.popPose();
    }
}