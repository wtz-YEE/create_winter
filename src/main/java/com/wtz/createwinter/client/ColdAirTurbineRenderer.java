package com.wtz.createwinter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.wtz.createwinter.block.ColdAirTurbineBlockEntity;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

public class ColdAirTurbineRenderer extends KineticBlockEntityRenderer<ColdAirTurbineBlockEntity> {
    public ColdAirTurbineRenderer(BlockEntityRendererProvider.Context a) {
        super(a);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(ColdAirTurbineBlockEntity a, BlockState b) {
        return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, b);
    }

    @Override
    protected void renderSafe(ColdAirTurbineBlockEntity a, float b, PoseStack c, MultiBufferSource d, int e, int f) {
        BlockState g = getRenderedBlockState(a);
        RenderType h = getRenderType(a, g);
        renderRotatingBuffer(a, getRotatedModel(a, g), c, d.getBuffer(h), e);
    }
}